"""Regression tests for each validation and execution boundary."""

import json
import unittest
from unittest.mock import Mock

from evaluate import replay_model_calls
from tool import IssueHost, MAX_CALLS, TOOL


class IssueHostTest(unittest.TestCase):
    def setUp(self):
        self.lookup = Mock(return_value="IN_PROGRESS")
        self.host = IssueHost(self.lookup)

    def assert_error(self, result, code):
        self.assertTrue(result["is_error"])
        payload = json.loads(result["content"])
        self.assertEqual(payload["code"], code)
        self.assertTrue(payload["reason"])
        return payload["reason"]

    def test_exact_status_and_correlation(self):
        result = self.host.dispatch("use_1", TOOL["name"], '{"issue_id":"AIM-101"}')
        self.assertEqual(result["type"], "tool_result")
        self.assertEqual(result["tool_use_id"], "use_1")
        self.assertFalse(result["is_error"])
        self.assertEqual(json.loads(result["content"]), {"issue_id": "AIM-101", "status": "IN_PROGRESS"})
        self.lookup.assert_called_once_with("AIM-101")

    def test_rejects_invalid_schema_before_lookup(self):
        cases = [
            ("{}", "required"), ('{"issue_id":101}', "string"),
            ('{"issue_id":null}', "string"), ('{"issue_id":true}', "string"),
            ('["AIM-101"]', "object"), ('{"issue_id":"aim-101"}', "AIM-"),
            ('{"issue_id":"AIM-01"}', "AIM-"), ('{"issue_id":"AIM-0"}', "AIM-"),
            ('{"issue_id":"AIM-100000"}', "AIM-"),
            ('{"issue_id":"AIM-101\\n"}', "AIM-"),
            ('{"issue_id":"AIM-101","private_field":"test-only-value"}', "extra"),
        ]
        for raw, hint in cases:
            with self.subTest(raw=raw):
                result = IssueHost(self.lookup).dispatch("use_1", TOOL["name"], raw)
                self.assertIn(hint, self.assert_error(result, "INVALID_ARGUMENTS"))
                self.assertNotIn("test-only-value", result["content"])
        self.lookup.assert_not_called()

    def test_rejects_invalid_json_before_lookup(self):
        cases = ['{', '{"issue_id":NaN}', '{"issue_id":"AIM-101","issue_id":"AIM-102"}', " " * 513]
        for raw in cases:
            with self.subTest(raw=raw):
                result = IssueHost(self.lookup).dispatch("use_1", TOOL["name"], raw)
                self.assert_error(result, "INVALID_JSON")
        self.lookup.assert_not_called()

    def test_unknown_tool_is_denied(self):
        result = self.host.dispatch("use_1", "update_issue", '{"issue_id":"AIM-101"}')
        self.assert_error(result, "UNKNOWN_TOOL")
        self.lookup.assert_not_called()

    def test_missing_issue_distinct_from_bad_input(self):
        self.lookup.return_value = None
        result = self.host.dispatch("use_1", TOOL["name"], '{"issue_id":"AIM-999"}')
        self.assert_error(result, "ISSUE_NOT_FOUND")
        self.lookup.assert_called_once_with("AIM-999")

    def test_fix_invalid_argument_on_next_call(self):
        result = self.host.dispatch("use_1", TOOL["name"], '{"issue_id":101}')
        self.assertIn("string", self.assert_error(result, "INVALID_ARGUMENTS"))
        self.lookup.assert_not_called()
        corrected = self.host.dispatch("use_2", TOOL["name"], '{"issue_id":"AIM-101"}')
        self.assertEqual(corrected["tool_use_id"], "use_2")
        self.assertFalse(corrected["is_error"])
        self.lookup.assert_called_once_with("AIM-101")

    def test_repeated_call_does_not_repeat_lookup(self):
        self.host.dispatch("use_1", TOOL["name"], '{"issue_id":"AIM-101"}')
        result = self.host.dispatch("use_2", TOOL["name"], '{ "issue_id": "AIM-101" }')
        self.assert_error(result, "REPEATED_CALL")
        self.lookup.assert_called_once()
        with self.assertRaisesRegex(ValueError, "Duplicate"):
            self.host.dispatch("use_1", TOOL["name"], '{"issue_id":"AIM-102"}')

    def test_rejects_unusable_call_id(self):
        with self.assertRaisesRegex(ValueError, "invalid"):
            self.host.dispatch("", TOOL["name"], '{"issue_id":"AIM-101"}')
        self.lookup.assert_not_called()

    def test_call_budget_blocks_lookup(self):
        for index in range(MAX_CALLS):
            self.host.dispatch(f"use_{index}", TOOL["name"], "{}")
        result = self.host.dispatch("use_final", TOOL["name"], '{"issue_id":"AIM-101"}')
        self.assert_error(result, "CALL_LIMIT")
        self.lookup.assert_not_called()

    def test_lookup_failure_does_not_leak_exception(self):
        self.lookup.side_effect = OSError("test-only-value")
        result = self.host.dispatch("use_1", TOOL["name"], '{"issue_id":"AIM-101"}')
        self.assert_error(result, "LOOKUP_FAILED")
        self.assertNotIn("test-only-value", result["content"])

    def test_batch_results_match_ids_and_invalid_call_cannot_read(self):
        calls = [
            {"id": "use_2", "function": {"name": TOOL["name"], "arguments": '{"issue_id":102}'}},
            {"id": "use_1", "function": {"name": TOOL["name"], "arguments": '{"issue_id":"AIM-101"}'}},
        ]
        choice = {"finish_reason": "tool_calls", "message": {"tool_calls": calls}}
        _, observations = replay_model_calls(self.host, choice)
        self.assertEqual([result["tool_use_id"] for result, _ in observations], ["use_2", "use_1"])
        self.assertEqual([reads for _, reads in observations], [0, 1])
        self.assert_error(observations[0][0], "INVALID_ARGUMENTS")
        self.assertFalse(observations[1][0]["is_error"])
        self.lookup.assert_called_once_with("AIM-101")

    def test_truncated_reply_never_executes(self):
        call = {"id": "use_1", "function": {"name": TOOL["name"], "arguments": '{"issue_id":"AIM-101"}'}}
        with self.assertRaisesRegex(ValueError, "did not finish"):
            replay_model_calls(self.host, {"finish_reason": "length", "message": {"tool_calls": [call]}})
        self.lookup.assert_not_called()


if __name__ == "__main__":
    unittest.main()
