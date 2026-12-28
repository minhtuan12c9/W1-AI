"""Compatibility entry point. v1.0 offline prototype preserved in prior Git commit.
v1.1 calls real local LLM; no deterministic routing or fabricated outputs.
Run live_eval.py prompt/trigger/redteam-config; see README.
"""
from live_eval import prompt_eval, provenance

if __name__=="__main__":
    provenance()
    prompt_eval()
