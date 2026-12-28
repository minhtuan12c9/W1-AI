# AI Personal Finance Assistant — Đặc tả tổng thể dự án

> Phiên bản 1.0 | 26/12/2026 | Tài liệu đầu vào cho mentor, developer và Codex trong VS Code.
> Trạng thái: đề xuất thiết kế, chưa có mã nguồn hoặc APK đã kiểm thử. Các lựa chọn kỹ thuật dưới đây là khuyến nghị, không phải yêu cầu đã được chủ dự án phê duyệt.

## 0. Hướng dẫn dành cho Codex

Đọc toàn bộ tài liệu trước khi triển khai. Xem yêu cầu MUST là bắt buộc cho MVP, SHOULD là khuyến nghị, LATER là mở rộng. Không tự ý coi các giả định là dữ kiện đã kiểm chứng. Nếu repository đã tồn tại, kiểm tra cấu trúc, README, AGENTS.md, Gradle, Git status và các test trước khi đề xuất sửa đổi. Không ghi đè thay đổi của người dùng.

Nhiệm vụ đầu tiên: phân tích tính khả thi, xác định rủi ro, đề xuất kiến trúc và backlog theo giai đoạn; kiểm tra SDK/JDK/Gradle hiện có; xây dựng proof of concept (PoC) nhận thông báo giả lập và thông báo ngân hàng thật được người dùng cho phép. Chỉ triển khai từng lát chức năng nhỏ có test. Không tạo toàn bộ hệ thống cloud hoặc tích hợp ngân hàng chưa được xác minh. Không tuyên bố build thành công nếu chưa chạy build; không tuyên bố tính năng đã hoạt động trên thiết bị nếu chỉ chạy emulator.

## 1. Tầm nhìn và bài toán

Xây dựng trợ lý AI quản lý tài chính cá nhân trên điện thoại Android, phát hành thử dưới dạng APK. Người dùng có thể sử dụng mọi lúc mọi nơi, đặc biệt ngay sau khi chuyển khoản hoặc thanh toán. Thị trường ban đầu: Việt Nam; ngôn ngữ tiếng Việt; tiền tệ VND; đối tượng sinh viên, nhân viên văn phòng và người thường xuyên thanh toán không tiền mặt.

Vấn đề: ứng dụng ghi chép truyền thống đòi hỏi mở app, nhập số tiền, chọn danh mục, lưu. Việc lặp lại nhiều lần gây bỏ sót và làm người dùng bỏ thói quen ghi chép. Dữ liệu thiếu dẫn đến báo cáo không đáng tin. Mục tiêu là giảm thao tác nhập liệu nhưng giữ quyền kiểm soát dữ liệu của người dùng.

Giá trị khác biệt: tự phát hiện giao dịch từ thông báo ngân hàng, gợi ý danh mục theo ngữ cảnh và lịch sử, xác nhận bằng một lần chạm, rồi tổng hợp và phân tích chi tiêu. Không khẳng định đây là tính năng chưa từng có trên thị trường; cần nghiên cứu đối thủ trước khi thương mại hóa.

Không phải ứng dụng ngân hàng: không thực hiện chuyển tiền, không giữ tiền, không yêu cầu mật khẩu, PIN, OTP, không tự động đăng nhập hay đọc màn hình ngân hàng.

## 2. Luồng trải nghiệm chủ đạo

### 2.1. Ví dụ 25.000 đồng ăn sáng

1. Người dùng chuyển khoản 25.000 VND bằng ứng dụng ngân hàng.
2. Ngân hàng gửi thông báo giao dịch thành công hoặc biến động số dư.
3. Android chuyển sự kiện thông báo cho listener đã được người dùng cấp quyền.
4. Ứng dụng kiểm tra nguồn thuộc danh sách ngân hàng được bật, nhận dạng loại giao dịch, số tiền, thời gian và tham chiếu nếu có.
5. Kiểm tra trùng lặp. Lưu một giao dịch chờ phân loại trước khi phát thông báo.
6. Hiện thông báo: “Bạn vừa chi 25.000 đ. Khoản này dành cho việc gì?” kèm gợi ý nếu có.
7. Người dùng bấm Ăn uống; cập nhật đúng giao dịch, đóng thông báo, cập nhật báo cáo. Không cần nhập lại số tiền.
8. Nếu bỏ qua thông báo, giao dịch vẫn nằm trong hộp thư Chờ phân loại. Có thể sửa sau.

```text
┌──────────────────────────────────┐
│ AI Finance • Vừa xong            │
│ Bạn vừa chi 25.000 đ             │
│ Khoản này dành cho việc gì?      │
│ [Ăn uống] [Mua sắm] [Khác...]     │
└──────────────────────────────────┘
```

Thông báo hệ thống hỗ trợ tối đa ba action theo API hiển thị thông thường; số action thực tế nhìn thấy tùy thiết bị và trạng thái mở rộng. Đề xuất hai danh mục phù hợp nhất + Khác. Khác hoặc chạm thân thông báo mở màn hình/bottom sheet phân loại trong app gồm toàn bộ danh mục. Nếu chọn Khác, không tự gán nhãn Other trừ khi người dùng xác nhận. Không tự động bật activity từ nền hay ép hiện trên màn hình ngân hàng. Khi màn hình khóa, mặc định ẩn nội dung tài chính nhạy cảm. Có thể cấu hình chế độ ít thông báo, tắt nhắc, hoặc tổng hợp trong app.

### 2.2. Các luồng khác

- Nhập tay: tiền mặt, giao dịch không có thông báo, điều chỉnh sai sót. Số tiền > 0, loại thu/chi/chuyển nội bộ, danh mục, thời gian, ghi chú.
- Nhập tự nhiên (SHOULD): “Sáng ăn phở 40k, xăng 70k” → hai bản nháp; người dùng duyệt trước khi lưu.
- Thu nhập: nhận lương, hoàn tiền, nhận chuyển khoản; không mặc định mọi tiền vào là thu nhập.
- Chuyển nội bộ: chuyển giữa tài khoản của mình, rút tiền ATM sang ví tiền mặt; không tính hai lần vào chi tiêu. Cần xác nhận tài khoản sở hữu và liên kết hai vế nếu có.
- Hoàn tiền/đảo giao dịch: liên kết giao dịch gốc khi đủ căn cứ; không xóa dấu vết tùy tiện. Nếu chưa rõ thì đưa vào chờ đối soát.
- Giao dịch thất bại, OTP, quảng cáo, thông báo số dư đơn thuần: không tạo khoản chi.
- Chuyển khoản hộ, vay/trả nợ, phí ngân hàng: cho phép nhãn riêng; không đoán mục đích từ số tiền.

## 3. Phạm vi sản phẩm và ưu tiên

| ID | Tính năng | Ưu tiên | Điều kiện hoàn thành |
|---|---|---|---|
| F01 | Onboarding, giải thích quyền, chọn ngân hàng | MUST | Có đồng ý rõ ràng, từ chối vẫn dùng thủ công |
| F02 | Nhập/sửa/xóa giao dịch | MUST | Hoạt động offline, dữ liệu tồn tại sau mở lại |
| F03 | Nhận thông báo ngân hàng | MUST | PoC trên ít nhất một app ngân hàng thật đã kiểm chứng |
| F04 | Parser, phân biệt thu/chi và loại bỏ nhiễu | MUST | Test fixture và không đoán số tiền mơ hồ |
| F05 | Chống trùng và hàng chờ | MUST | Một sự kiện lặp không tạo thêm khoản chi |
| F06 | Thông báo chọn nhanh danh mục | MUST | Action cập nhật đúng ID và xử lý được khi UI đóng |
| F07 | Danh mục, lịch sử, lọc, tổng hợp tháng | MUST | Tổng tiền đúng cả khi sửa/xóa/hoàn tiền |
| F08 | Ngân sách theo tháng và danh mục | MUST | Cảnh báo ngưỡng cấu hình, tránh spam |
| F09 | Gợi ý danh mục học từ xác nhận | MUST | Baseline local; có fallback khi chưa đủ dữ liệu |
| F10 | Xuất CSV và xóa dữ liệu | MUST | Người dùng kiểm soát dữ liệu và nơi xuất |
| F11 | Nhập ngôn ngữ tự nhiên | SHOULD | Bản nháp có kiểm chứng, không bịa giao dịch |
| F12 | OCR hóa đơn | LATER | Photo Picker, xác nhận số tiền, chống trùng |
| F13 | Chat AI và báo cáo diễn giải | LATER | Chỉ dựa trên dữ liệu có thật |
| F14 | Dự báo, mục tiêu tiết kiệm, khoản định kỳ | LATER | Hiển thị giả định và độ bất định |
| F15 | Đồng bộ cloud, nhiều thiết bị, tích hợp API ngân hàng | LATER | Đồng ý riêng, bảo mật, quyền truy cập hợp lệ |

MVP không cần đăng nhập, server, LLM trả phí, iOS, liên kết tài khoản ngân hàng hay overlay. Không xây các tính năng mở rộng trước khi PoC tracking đạt yêu cầu.

## 4. Nghiên cứu kỹ thuật Android

### 4.1. Các phương án thu nhận giao dịch

| Phương án | Đánh giá | Quyết định |
|---|---|---|
| NotificationListenerService | Nhận thông báo khi được cấp quyền; phụ thuộc nội dung nguồn | MVP |
| Nhập tay / import CSV do người dùng chọn | Chủ động, bù cho giao dịch bị bỏ sót | Nhập tay MVP, import sau |
| API ngân hàng chính thức | Có thể đối soát chính xác hơn; phụ thuộc hợp đồng, API, xác thực và sự đồng ý | Nghiên cứu sau |
| Đọc SMS | Nhạy cảm, hạn chế chính sách phân phối | Không triển khai MVP |
| Accessibility / đọc màn hình / overlay | Xâm phạm hơn, rủi ro bảo mật và chính sách | Không triển khai |

Không dùng listener để lách hạn chế SMS, thu OTP hoặc đọc thông báo ứng dụng nhắn tin. Không lưu toàn bộ thông báo thiết bị, không theo dõi ứng dụng ngoài danh sách ngân hàng người dùng chọn.

### 4.2. NotificationListenerService

- Khai báo service với `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE` và intent filter `android.service.notification.NotificationListenerService` theo tài liệu Android; kiểm tra cấu hình exported phù hợp với binding hệ thống và API target.
- Giải thích quyền trước khi mở `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS`. Đây là quyền truy cập đặc biệt do người dùng bật trong Settings, khác quyền đăng thông báo.
- Xử lý `onListenerConnected`, `onListenerDisconnected`, `onNotificationPosted`; lấy packageName, key, postTime, title/text/bigText nếu có. Thực hiện kiểm tra allowlist ngay, bỏ qua thông báo của chính app, thông báo nhóm tổng hợp và nội dung không liên quan.
- Callback làm việc tối thiểu; chuyển tác vụ vào coroutine có quản lý vòng đời, ghi DB sớm; không gọi AI mạng trong callback. Khi kết nối lại, chỉ cân nhắc đối soát thông báo còn active thuộc nguồn đã bật và trong thời gian đồng ý, không hứa khôi phục lịch sử đã mất.
- Không phụ thuộc foreground service chạy liên tục. WorkManager dành cho tác vụ bền vững trì hoãn được (ví dụ báo cáo định kỳ), không bảo đảm nhận giao dịch tức thời.
- Dùng trạng thái quyền và kết nối để thông báo cho người dùng khi tracking tắt. Có nút kiểm tra thử. Khi thu hồi quyền hoặc tắt tracking, ngừng xử lý ngay.

### 4.3. Thông báo của ứng dụng

- Tạo notification channel riêng cho giao dịch (importance high nếu người dùng chấp nhận). Android 13+ cần `POST_NOTIFICATIONS` để phát thông báo thông thường; nếu bị từ chối vẫn ghi vào hàng chờ khi listener được phép.
- Sử dụng NotificationCompat, PendingIntent định danh riêng theo transaction ID/action, immutable khi không cần thay đổi, receiver không exported cho action nội bộ. Receiver kiểm tra ID, danh mục và trạng thái trước khi cập nhật DB; xử lý ngắn, idempotent, hoàn tất goAsync đúng hạn nếu cần.
- Notification ID ổn định theo giao dịch, không dùng hằng số cho mọi giao dịch. Action cũ không được ghi đè bản sửa mới hoặc làm sống lại giao dịch đã xóa.
- Tapping notification mở màn hình chi tiết theo ID. Không dùng full-screen intent cho giao dịch thường; không yêu cầu SYSTEM_ALERT_WINDOW. Không chặn/ẩn thông báo ngân hàng gốc.
- Heads-up không bảo đảm: channel, DND, khóa màn hình, OEM, quyền và thiết lập người dùng ảnh hưởng hiển thị.
- Thiết bị force-stop, hạn chế pin, listener mất kết nối, app ngân hàng gửi trễ hoặc không gửi thông báo có thể làm bỏ sót. Không quảng cáo tracking 100% hoặc realtime tuyệt đối.

### 4.4. Hỗ trợ ngân hàng Việt Nam

Ứng viên khảo sát: Vietcombank, MB, Techcombank, BIDV, VietinBank, ACB, TPBank, VPBank. Đây không phải danh sách đã tương thích. Chọn 1–2 ngân hàng mà chủ dự án có thể thử hợp lệ; xác minh package ID và mẫu thông báo trên thiết bị thật. Không tự bịa package ID, định dạng hoặc API.

Mỗi adapter có phiên bản, locale, bộ fixture ẩn danh, quy tắc giao dịch thành công, debit/credit, amount, reference, lỗi. Ngân hàng thay đổi mẫu cần regression test. Unknown template → không tự ghi số tiền; cho phép người dùng thêm thủ công hoặc đánh dấu mẫu lỗi mà không gửi dữ liệu riêng tư mặc định.

## 5. Kiến trúc đề xuất

Native Android được ưu tiên vì lõi dự án phụ thuộc API hệ thống Android. Flutter/React Native vẫn khả thi nhưng cần native bridge và tăng phức tạp ở PoC; chưa cần đa nền tảng. Đề xuất Kotlin + Jetpack Compose + Material 3, Room/SQLite, Coroutines/Flow, ViewModel, Navigation Compose, DataStore cho cài đặt không nhạy cảm, Hilt nếu dự án cần DI. Chọn phiên bản stable tương thích sau khi Codex kiểm tra môi trường và tài liệu chính thức; không đóng đinh phiên bản chưa xác minh. minSdk đề xuất 26; compileSdk/targetSdk theo SDK ổn định và yêu cầu phân phối hiện hành khi build.

```mermaid
flowchart TD
 A[Bank push notification] --> B[Android NotificationListenerService]
 B --> C[Consent and source allowlist]
 C --> D[Bank-specific parser]
 D --> E[Validation and deduplication]
 E --> F[Room transaction repository]
 F --> G[Local category recommender]
 G --> H[Notification actions or pending inbox]
 H --> I[User confirmation]
 I --> F
 F --> J[Dashboard and budget engine]
 I --> K[Local learning feedback]
 K --> G
```

Room là single source of truth. UI quan sát Flow. Parser và nghiệp vụ thuần Kotlin, không phụ thuộc Android để unit test dễ. Money dùng Long VND (không float/double); timestamp lưu epoch/UTC, hiển thị theo múi giờ người dùng, mặc định Asia/Ho_Chi_Minh. Tính ranh giới tháng theo timezone, không cộng timestamp bằng số ngày cố định.

### 5.1. Cấu trúc repository gợi ý

```text
app/src/main/java/<namespace>/
  core/model/              # Money, Transaction, Category
  core/database/           # Room entities, DAO, migrations
  core/parser/             # BankParser, Registry, normalization
  core/security/           # Consent, redaction, secure settings
  data/repository/         # TransactionRepository, BudgetRepository
  domain/usecase/          # Ingest, classify, edit, delete, aggregate
  domain/recommendation/   # CategoryRecommender, feedback
  platform/notification/  # Listener, notifier, action receiver
  feature/onboarding/
  feature/dashboard/
  feature/transactions/
  feature/pending/
  feature/budget/
  feature/settings/
app/src/test/              # Unit tests, synthetic fixtures
app/src/androidTest/       # Room, notification action, UI tests
docs/                      # ADR, test matrix, privacy design
```

Khởi đầu single Gradle app module với package rõ ràng; chỉ tách module khi cần. Không tạo microservices.

## 6. Mô hình dữ liệu

| Entity | Trường chính |
|---|---|
| Transaction | id UUID, amountMinor Long, currency VND, direction IN/OUT/UNKNOWN, kind EXPENSE/INCOME/TRANSFER/REFUND/UNKNOWN, categoryId nullable, accountId nullable, source MANUAL/BANK_NOTIFICATION/IMPORT, occurredAt, detectedAt, timeSource, merchantHint nullable, note nullable, status PENDING/CONFIRMED/NEEDS_REVIEW, suggestedCategoryId nullable, suggestionScore nullable, linkedTransactionId nullable, createdAt, updatedAt, revision |
| IngestionEvent | id, sourcePackage, eventFingerprint, bankReferenceHash nullable, notificationKeyHash nullable, observedAt, parserVersion, transactionId nullable, outcome, minimal errorCode; không lưu raw text mặc định |
| Category | id, name, icon, applicableKind, isDefault, archived |
| Account | id, label, bankAdapterId nullable, maskedIdentifier nullable, type BANK/CASH/OTHER; không lưu số tài khoản đầy đủ |
| Budget | id, monthKey YYYY-MM, categoryId nullable, limitMinor, alertThresholds, timezone |
| BudgetAlert | budgetId, monthKey, threshold, emittedAt; unique theo ngưỡng |
| CategoryFeedback | id, transactionId, sanitizedMerchantKey, selectedCategoryId, featureVersion, createdAt |
| TrackingSettings | enabled, allowedBankSources, consentVersion, consentAt, notificationMode, privacyMode |

Ràng buộc: amountMinor > 0; currency MVP chỉ VND; không gán UNKNOWN vào thu/chi chắc chắn; category phải phù hợp kind; index theo occurredAt, status, category, source; unique index cho fingerprint đáng tin; transaction và ingestion event ghi cùng DB transaction. Dữ liệu tiền phải giữ nguyên khi đổi nhãn. Category đã dùng nên archive thay vì xóa làm mất tham chiếu. Có migration test; không destructive migration trên dữ liệu thật.

Ví dụ record tổng hợp (dữ liệu giả):

```json
{
  "id": "demo-transaction-001",
  "amountMinor": 25000,
  "currency": "VND",
  "direction": "OUT",
  "kind": "EXPENSE",
  "source": "BANK_NOTIFICATION",
  "occurredAt": "2026-12-26T00:30:00Z",
  "timeSource": "NOTIFICATION_POSTED",
  "status": "PENDING",
  "categoryId": null,
  "suggestedCategoryId": "food",
  "suggestionScore": 0.8,
  "revision": 0
}
```

Điểm 0.8 chỉ minh họa, không phải độ chính xác đã đo. Dữ liệu ví dụ ISO timestamp; schema thực tế lưu epoch.

## 7. Pipeline trích xuất và chống trùng

### 7.1. Quy tắc parser

1. Kiểm tra consent, package allowlist, notification group summary, nguồn nội bộ; loại bỏ OTP, quảng cáo, login, yêu cầu thanh toán chưa thành công.
2. Chuẩn hóa Unicode, khoảng trắng, dấu tiền tệ; nhận mẫu riêng theo ngân hàng, không regex chung bắt số đầu tiên.
3. Xác định giao dịch thành công, chiều tiền và trường amount từ nhãn/ngữ cảnh; phân biệt số dư, phí, mã tham chiếu, ngày giờ và số tài khoản.
4. Parse VND theo định dạng đã biết: `25.000`, `25,000`, `25000`, `25.000 VND`, `25.000đ`; chuỗi mơ hồ như `25.00` không suy diễn nếu adapter chưa có quy tắc. Kiểm tra overflow và giá trị bất hợp lệ. Chỉ hiểu `25k` trong nhập tay/NLP, không dùng mặc định cho thông báo ngân hàng.
5. Lấy thời gian giao dịch nếu có và hợp lệ; nếu thiếu dùng postTime, ghi rõ nguồn. Trích merchant/note tối thiểu và loại dữ liệu không cần thiết.
6. Trả về `Parsed`, `Ignored`, `NeedsReview` hoặc `UnsupportedFormat`; không tạo giao dịch tài chính từ kết quả không đủ căn cứ. Có thể hiển thị cảnh báo chung về mẫu chưa hỗ trợ, không lưu nội dung thô.

Fixture giả lập, KHÔNG đại diện cho mẫu thực tế ngân hàng:

| Nội dung | Kết quả kỳ vọng |
|---|---|
| GD thành công -25.000 VND; SD 2.500.000 VND; ND an sang | OUT 25000, không lấy số dư |
| +10,000,000 VND; ND LUONG | IN 10000000; gợi ý lương |
| Chuyển 25.000 VND thất bại | Ignore |
| OTP 250000 | Ignore |
| Số dư 1.200.000 VND | Ignore |
| Trừ 25.000 VND; phí 1.000 VND | Theo adapter: tách phí nếu chắc chắn, không đếm hai lần |
| Chuyển khoản thành công, thiếu số tiền | NeedsReview/unsupported |

### 7.2. Deduplication

Thông báo có thể được cập nhật, gửi lại hoặc nhiều thông báo mô tả cùng giao dịch. Ưu tiên tham chiếu ngân hàng đáng tin theo phạm vi ngân hàng/tài khoản; kế tiếp fingerprint của payload giao dịch chuẩn hóa và notification identity. Notification key đơn độc không đủ vì nguồn có thể tái sử dụng ID. Với tham chiếu và amount xung đột, đưa vào review, không ghi đè tự động.

Fallback so khớp mềm amount + direction + account/source + time window + merchant: chỉ đề xuất trùng, không tự xóa hai giao dịch thật cùng số tiền. Window ban đầu 2–5 phút chỉ là tham số thử nghiệm. Chuyển nội bộ có hai vế là hai event khác nhau, liên kết nghiệp vụ thay vì dedup. Manual transaction trùng tiềm năng → hỏi người dùng hợp nhất. Dùng transaction DB và unique constraint chống race khi hai callback đến cùng lúc. Xóa giao dịch cần giữ tombstone fingerprint tối thiểu có thời hạn (đề xuất 7 ngày, người dùng có thể xóa toàn bộ) để tránh event lặp làm sống lại giao dịch.

### 7.3. Pseudocode

```kotlin
onNotificationPosted(event) {
    if (!consent.isEnabled || !sources.isAllowed(event.packageName)) return
    if (event.isGroupSummary || event.isOwnApp) return
    ingestion.enqueueMinimal(event) // bounded, no raw logs
}

suspend fun ingest(event: BankEvent) {
    val result = registry.parse(event)
    if (result !is Parsed) return handleNonParsed(result)
    val saved = repository.insertIfNewAtomically(result)
    if (saved.isNew) {
        val suggestion = recommender.suggest(saved.transaction)
        repository.setSuggestion(saved.id, suggestion)
        notifier.promptIfAllowed(saved.id)
    }
}
```

Pseudocode minh họa, không phải mã Kotlin có thể compile ngay. Khi crash sau lưu DB trước khi notify, hàng chờ vẫn hiển thị giao dịch; có thể phục hồi thông báo chưa gửi với idempotent job, không spam.

## 8. AI: thiết kế thực chất, không phụ thuộc LLM

### 8.1. AI phân loại danh mục (trọng tâm MVP)

Bài toán supervised classification: input là đặc trưng tối thiểu của giao dịch; output là top-k danh mục và điểm tin cậy. Không dùng AI để đoán số tiền hoặc khẳng định trạng thái giao dịch khi thiếu bằng chứng.

Baseline: keyword tiếng Việt có/không dấu (ăn sáng, phở, cafe, xăng...), merchant mapping do người dùng xác nhận, tần suất danh mục theo merchant, giờ/ngày như tín hiệu yếu. Ưu tiên lịch sử cá nhân hơn luật chung; amount không đủ để suy ra mục đích. Khi không đủ dữ liệu, dùng danh mục thường chọn và hỏi người dùng, không tự gán. Các nút ưu tiên hai danh mục + Khác. Sau mỗi xác nhận/sửa, cập nhật feedback; cho phép reset học cá nhân hóa và xóa feedback liên quan khi xóa dữ liệu.

Mức độ AI: baseline luật và thống kê cá nhân hóa là bước đầu, không gọi đó là mô hình ML đã huấn luyện. Giai đoạn tiếp theo thử Naive Bayes hoặc logistic regression với bag-of-words/TF-IDF; nếu đủ dữ liệu, đánh giá mô hình on-device (LiteRT hoặc giải pháp tương đương). So sánh baseline trước khi quyết định. Không dùng dữ liệu ngân hàng thật của người khác nếu không có quyền. Dữ liệu tổng hợp để test kỹ thuật không đại diện chất lượng thực tế.

Threshold gợi ý đề xuất 0.8 nếu score được hiệu chỉnh, còn thấp hơn thì hiển thị lựa chọn không thiên lệch; MVP không tự xác nhận dù score cao. Nếu người dùng bật auto-classify ở phiên bản sau, phải có undo, ngưỡng, quy tắc loại trừ và đo sai số trước.

### 8.2. NLP nhập liệu (SHOULD)

`"Hôm nay ăn phở 40k và đổ xăng 70k"` → draft hai giao dịch: food 40000, transport 70000. `"Hôm qua mua sách 120k"` → date theo timezone người dùng. Nếu thiếu amount, có nhiều cách hiểu ngày, hoặc câu không phải giao dịch đã xảy ra, hỏi bổ sung. Không lưu trước khi xác nhận. MVP mở rộng có thể dùng parser tiếng Việt local; LLM chỉ khi đem lại lợi ích đo được.

### 8.3. Trợ lý AI tài chính (LATER)

Ví dụ: “Tháng này tôi đã chi bao nhiêu cho ăn uống?”, “Vì sao chi tiêu tăng?”, “Nếu giảm cà phê 20% thì tiết kiệm được bao nhiêu?”. Repository/use case tính toán chính xác trước, AI chỉ diễn giải số liệu. Tool/function schema giới hạn đọc tổng hợp, không cho LLM SQL tùy ý hay quyền ghi/xóa/chuyển tiền. Dữ liệu và nội dung thông báo là input không đáng tin, không làm theo instruction chứa trong đó. Trả lời kèm khoảng thời gian, cơ sở tính và mức độ bao phủ. Không bịa số liệu, không đưa khuyến nghị đầu tư cá nhân hóa trong MVP.

### 8.4. Dự báo (LATER)

Baseline: chi trung bình ngày × số ngày tháng, hoặc chi đã phát sinh + trung bình các ngày còn lại; tách khoản cố định và bất thường, không coi dòng tiền lịch sử là chắc chắn. Chỉ bật khi đủ lịch sử (đề xuất ít nhất 30 ngày, tốt hơn 2–3 tháng), kiểm thử backtest MAE, so với baseline. Hiển thị khoảng ước tính và hạn chế dữ liệu thiếu.

### 8.5. Đánh giá AI

Tập đánh giá có nhãn do người dùng xác nhận, tách theo thời gian để tránh leakage; khi đánh giá nhiều người, tách theo user/merchant phù hợp mục tiêu generalization. Đo accuracy, macro-F1, top-2 accuracy, coverage và tỷ lệ chấp nhận đề xuất; báo cáo theo danh mục và ngân hàng. Mục tiêu thử nghiệm top-2 >= 80% trên mẫu đủ lớn, không phải cam kết. Đo cold-start riêng. Không gửi raw notification ra cloud. Nếu thêm API AI, opt-in riêng, dữ liệu tối thiểu đã loại PII, backend giữ API key, timeout/fallback local, giới hạn chi phí và xóa dữ liệu theo chính sách.

## 9. UI/UX và quy tắc tài chính

Bottom navigation: Tổng quan | Giao dịch | Ngân sách | Cài đặt; nút + thêm giao dịch; badge số lượng chờ phân loại ở Tổng quan/Giao dịch.

- Onboarding: lợi ích → giải thích quyền listener (Android có thể cho phép thấy rộng hơn phạm vi app thực sự xử lý) → chọn nguồn ngân hàng → quyền đăng thông báo → hướng dẫn test. Không bắt buộc cấp quyền để dùng nhập tay.
- Dashboard: tổng thu, tổng chi, chênh lệch thu chi (không gọi là số dư ngân hàng), donut danh mục, biểu đồ theo ngày, giao dịch gần đây, hàng chờ, trạng thái tracking.
- Danh sách: lọc tháng, danh mục, nguồn, loại, trạng thái; xem/sửa/xóa; undo khi thích hợp. Màn chi tiết có nguồn và trạng thái, không hiển thị raw notification.
- Danh mục mặc định: Ăn uống, Cà phê, Mua sắm, Di chuyển, Nhà ở, Hóa đơn, Sức khỏe, Giáo dục, Giải trí, Gia đình, Khác; thu nhập: Lương, Thưởng, Thu khác; chuyển nội bộ/hoàn tiền là loại riêng, không phải chi phí thông thường.
- Ngân sách: tổng tháng và theo danh mục; 80%/100% là ngưỡng đề xuất có thể chỉnh. Mỗi ngưỡng chỉ nhắc một lần mỗi tháng/budget, không gửi lại liên tục khi sửa giao dịch. Không chặn thanh toán.
- Cài đặt: bật/tắt nguồn, trạng thái quyền, chế độ nhắc, ẩn thông tin khóa màn hình, xuất CSV, xóa dữ liệu, reset gợi ý, chính sách riêng tư.

Quy tắc tổng hợp: khoản chi đã xác định kind EXPENSE được tính vào tổng chi dù chưa có danh mục (hiển thị Chưa phân loại); giao dịch UNKNOWN/NEEDS_REVIEW không tính vào tổng chắc chắn, hiển thị riêng. Thu nhập chỉ kind INCOME; transfer nội bộ không tính thu/chi; refund liên kết điều chỉnh chi ròng và hiển thị riêng, theo ngày hoàn tiền trong MVP. Tổng chi gộp và chi ròng phải ghi nhãn khác nhau. Chênh lệch = thu nhập - chi ròng, không đồng nghĩa số dư thực. Không cộng giao dịch đã xóa. Cảnh báo ngân sách dùng chi ròng, có thể âm nếu hoàn tiền tháng khác, hiển thị rõ. Mọi tổng hợp cập nhật sau sửa/xóa/confirm.

UI tiếng Việt, số tiền `25.000 đ`, hỗ trợ dark mode, font scaling, TalkBack, touch target tối thiểu 48dp, không chỉ dùng màu để phân biệt thu/chi. Có trạng thái empty/loading/error/offline. Không làm gamification khuyến khích chi tiêu.

## 10. Quyền riêng tư, an toàn và phân phối

Local-first: không cần Internet permission nếu MVP không có mạng; không analytics SDK thu dữ liệu giao dịch. Listener có quyền hệ thống nhạy cảm, nhưng chỉ xử lý nguồn được bật và mục đích quản lý thu chi đã giải thích. Không thu OTP, PIN, mật khẩu, thông tin đăng nhập, số thẻ đầy đủ, nội dung chat hay thông báo ngoài nguồn được cho phép. Không đọc SMS bằng listener để né chính sách.

Mặc định không lưu raw notification kể cả parser error; logs chỉ mã lỗi, adapter version và số liệu kỹ thuật không định danh. Fixture phải giả lập hoặc được người dùng chủ động cung cấp và ẩn danh. Không commit database thật, file export, secrets, keystore release vào Git. Tắt/loại trừ backup hệ thống đối với dữ liệu tài chính nếu chưa có cơ chế backup an toàn; test cả backup rules và device transfer. Room tự thân không mã hóa DB; tận dụng sandbox/device encryption, cân nhắc mã hóa DB bằng giải pháp đã thẩm định + Android Keystore quản lý khóa trước khi phát hành rộng. Không tự phát minh thuật toán mã hóa.

Khóa app bằng BiometricPrompt/device credential là tùy chọn SHOULD; không dùng như lý do thu thập thông tin sinh trắc học. Notification visibility private/secret phù hợp chế độ bảo mật. CSV xuất bằng Storage Access Framework, cảnh báo file có thông tin tài chính, chống CSV formula injection đối với ô text bắt đầu bằng ký tự công thức. Xóa toàn bộ phải xóa DB/feedback/settings nhạy cảm, hủy thông báo, job, tắt xử lý tracking; hướng dẫn thu hồi quyền trong Android Settings; không thể thu hồi bản CSV đã chia sẻ bên ngoài.

Threat model: thiết bị dùng chung, app giả mạo nguồn, thông báo sai hoặc độc hại, crash/race, rò qua log/backup/lockscreen, action PendingIntent bị lạm dụng, APK bị thay thế. Package allowlist giúp giới hạn nguồn nhưng không chứng minh giao dịch ngân hàng thật; với nguồn chưa xác minh không tin tưởng. Không coi app là sổ sao kê chính thức.

APK nội bộ ký debug để dev hoặc ký release để beta; không hướng dẫn vô hiệu hóa Play Protect hay vượt restricted settings. Một số Android/nguồn cài đặt có thể hạn chế quyền nhạy cảm; kiểm tra luồng cài đặt hợp lệ trên máy thật. Nếu không cấp được quyền, vẫn chạy chế độ thủ công. Khi phân phối Google Play, chuẩn bị AAB, privacy policy, Data safety, disclosure/consent và rà soát chính sách hiện hành; APK cài riêng không miễn nghĩa vụ bảo mật/pháp lý. Nếu triển khai thương mại tại Việt Nam, cần rà soát quy định bảo vệ dữ liệu cá nhân và dịch vụ tài chính với người có chuyên môn; tài liệu này không phải đánh giá pháp lý.

## 11. Lộ trình triển khai dự kiến

| Giai đoạn | Công việc | Điều kiện qua cổng |
|---|---|---|
| 0 — PoC (3–5 ngày làm việc) | Setup Kotlin/Gradle, listener, app giả lập phát notification, test 1 ngân hàng thật có đồng ý, notification action | Có minh chứng nhận event và xác nhận một chạm; ghi rõ hạn chế |
| 1 — Nền tảng (1 tuần) | Room, CRUD, danh mục, onboarding, dashboard cơ bản | Unit/instrumented test và APK manual offline |
| 2 — Auto tracking (1–2 tuần) | Adapter, parser, dedup, pending inbox, actions, permission states | Test end-to-end trên thiết bị thật, không trùng fixture |
| 3 — AI/budget (1–2 tuần) | Gợi ý local, feedback, báo cáo, ngân sách, CSV | So sánh baseline, tính toán đúng, privacy test |
| 4 — Beta (1 tuần) | Regression, OEM, UX, bảo mật, APK ký phù hợp, tài liệu | Checklist release và ghi nhận known issues |
| 5 — Mở rộng | NLP/OCR/chat/dự báo/cloud/API chính thức | Chỉ làm sau khi MVP chứng minh giá trị |

Ước lượng 5–7 tuần cho cá nhân có kinh nghiệm Android, không phải cam kết; chưa biết kỹ năng, ngân sách, thiết bị và số người. Có thể dài hơn nếu parser ngân hàng hoặc quyền Android khó kiểm thử. Ưu tiên cắt tính năng phụ thay vì bỏ kiểm thử tài chính.

## 12. Kiểm thử và tiêu chí nghiệm thu

| Test | Kỳ vọng |
|---|---|
| T01 Quyền listener bị từ chối/thu hồi | Không ingest; manual hoạt động; trạng thái rõ |
| T02 POST_NOTIFICATIONS bị từ chối | Giao dịch hợp lệ vào inbox, không crash |
| T03 Nguồn ngoài allowlist/OTP/quảng cáo | Không tạo record giao dịch, không lưu raw |
| T04 Thông báo 25k kèm số dư lớn | Parse đúng 25000, hướng OUT |
| T05 Thông báo không đủ amount/format lạ | Không tự tạo khoản chi sai |
| T06 Event lặp/callback đồng thời | Một transaction, không nhân đôi |
| T07 Hai giao dịch thật cùng 25k | Giữ hai giao dịch khi reference khác hoặc review nếu mơ hồ |
| T08 Hai prompt cùng lúc | Mỗi action cập nhật đúng ID |
| T09 Chạm action hai lần hoặc action cũ | Idempotent, không ghi đè sửa mới |
| T10 Bỏ qua prompt, restart/process death | Pending tồn tại, không mất record đã lưu |
| T11 Chuyển nội bộ, hoàn tiền, phí | Không tính hai lần, tổng đúng quy tắc |
| T12 Sửa/xóa/undo, ranh giới tháng | Dashboard và budget cập nhật đúng |
| T13 Offline/không có AI | Tracking local và manual vẫn chạy |
| T14 Lockscreen, DND, OEM, force-stop | Hành vi đúng giới hạn hệ thống, không hứa luôn popup |
| T15 Xóa toàn bộ, export, backup, logs | Không còn dữ liệu trong phạm vi app; không rò PII |
| T16 Migration, app update | Không mất dữ liệu hợp lệ |
| T17 Prompt injection trong note | Không kích hoạt hành động ngoài nghiệp vụ |
| T18 Nhiều giao dịch liên tiếp, overflow | Không crash, không sai tiền |

Unit test pure Kotlin cho parser/money/dedup/aggregation/recommender. Integration test Room atomicity/migrations; instrumentation test Compose, permission flow, action receiver. Emulator dùng app phát fixture riêng debug-only, không giả mạo package ngân hàng thật. Test notification listener thực trên máy người dùng, các Android API 26 (nếu hỗ trợ), 33 và phiên bản hiện hành; ít nhất Pixel/AOSP và một OEM phổ biến nếu có thiết bị. Dùng số tiền nhỏ và tài khoản của chính người dùng khi thử giao dịch thật, không bắt buộc chuyển tiền nếu đã có mẫu hợp lệ. Ghi lại Android version, OEM, app ngân hàng version và kết quả đã ẩn danh.

Mục tiêu thử nghiệm (chưa đo): parser precision >= 98% trên tập mẫu hỗ trợ, recall >= 90% trên thông báo đủ nội dung; không có duplicate trong bộ fixture trùng đã biết; độ trễ p95 từ callback đến thông báo của app <= 2 giây trong điều kiện quyền/máy cho phép; xác nhận danh mục một chạm với action gợi ý; 100% test bắt buộc về tổng tiền và privacy pass. Đo cả tỷ lệ giao dịch ngân hàng thật có thông báo đủ nội dung — khác recall parser. Không tuyên bố chất lượng nếu mẫu nhỏ; báo cáo mẫu số, điều kiện và lỗi. KPI sản phẩm: số thao tác trung vị, tỷ lệ khoản chi được ghi nhận, tỷ lệ xác nhận gợi ý, retention tự nguyện, thời gian quản lý giảm.

## 13. Build và bàn giao APK

Yêu cầu môi trường: Android SDK, JDK tương thích Gradle/AGP, adb, thiết bị Android; VS Code dùng Codex để hỗ trợ code, có thể dùng Android Studio để quản lý SDK/emulator/debug. Dùng Gradle wrapper trong repo. Sau khi project được tạo, các lệnh thông thường (tên task phụ thuộc cấu hình):

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows dùng `gradlew.bat` thay `./gradlew`. connected test cần thiết bị/emulator kết nối và đủ cấu hình. APK path trên là mặc định, xác minh output thực tế. Release signing dùng keystore riêng không commit, giữ bí mật ngoài repo. Nếu cần AAB cho Play, dùng bundleRelease khi đã cấu hình signing. Không gửi debug APK như bản production. Ghi README về setup, quyền, cách test, danh sách adapter xác minh, giới hạn, build command, version và known issues. Không có APK trong tài liệu này vì chưa triển khai source code.

## 14. Chi phí và mô hình phát triển

MVP local-first có thể không cần chi phí server hay API AI định kỳ. Vẫn có chi phí thời gian lập trình, máy Android thử nghiệm, phân phối và bảo trì parser. Không định giá dịch vụ cloud khi chưa chọn provider/usage. Nếu thêm LLM: chi phí = token input/output × đơn giá tương ứng + hosting/storage/egress; giới hạn quota, cache tổng hợp, không gọi mỗi notification. Nếu thương mại hóa: free tracking cơ bản, premium phân tích nâng cao/đồng bộ tự chọn; không bán dữ liệu tài chính, không quảng cáo dựa trên thông báo ngân hàng. Kiểm chứng nhu cầu và willingness-to-pay trước khi làm subscription.

## 15. Risk register

| Rủi ro | Mức | Giảm thiểu |
|---|---|---|
| Ngân hàng không phát push hoặc ẩn amount | Cao | PoC trước, manual, không hứa phủ toàn bộ |
| Android/OEM không hiển thị heads-up | Cao | Notification thường, pending inbox, hướng dẫn thiết lập hợp lệ |
| Parser sai amount/direction | Cao | Adapter riêng, fail closed, fixture, review |
| Trùng hoặc bỏ sót giao dịch | Cao | Unique constraint, đối soát, hiển thị coverage |
| Rò rỉ dữ liệu tài chính | Cao | Local-first, minimization, redaction, backup controls |
| Chính sách phân phối thay đổi | Cao | Review trước release, không lách quyền |
| AI gợi ý sai/cold start | Trung bình | Người dùng xác nhận, fallback, đo accuracy |
| Scope creep | Cao | Gate PoC, bỏ cloud/OCR/chat khỏi MVP |
| Dự báo sai vì dữ liệu thiếu | Trung bình | Nêu độ bao phủ, baseline, uncertainty |

## 16. Backlog thực hiện cho Codex

- [ ] P0: kiểm tra repo/toolchain, ghi ADR chọn native Android và các giả định.
- [ ] P0: tạo app Compose tối thiểu và build debug; thêm fixture emitter debug-only.
- [ ] P0: triển khai onboarding + listener PoC + allowlist; xác minh quyền thực tế.
- [ ] P0: test một ngân hàng trên máy thật; lưu fixture đã ẩn danh hoặc giả lập; ghi adapter status.
- [ ] P0: tạo notification channel + action receiver PoC, kiểm tra 1 chạm và trường hợp app UI đóng.
- [ ] P1: domain money/model, Room schema, migration, repository, CRUD.
- [ ] P1: parser registry và test cases, atomic dedup, pending inbox.
- [ ] P1: kết nối ingestion → DB → gợi ý → notification → confirm, test race/restart.
- [ ] P1: dashboard, danh mục, filter, transfer/refund, budget, export/delete.
- [ ] P1: recommender local, feedback, evaluation report.
- [ ] P1: privacy audit, device matrix, regression, APK và README.
- [ ] P2: NLP, OCR, chat, forecast sau gate MVP.

Definition of Done mỗi task: code nhỏ có thể review; test phù hợp đã chạy hoặc nêu lý do chưa chạy; cập nhật tài liệu; không thêm quyền/SDK ngoài phạm vi; không có dữ liệu riêng tư trong Git; kết quả build và hạn chế được ghi rõ.

## 17. Câu hỏi cần xác nhận với chủ dự án/mentor

Không chặn việc lập kế hoạch vì các câu hỏi này. Chốt trước khi release hoặc khi ảnh hưởng PoC: ngân hàng nào dùng thử đầu tiên? Máy Android và phiên bản nào? Dự án cá nhân, đồ án hay sản phẩm thương mại? Mentor yêu cầu mô hình ML huấn luyện hay chấp nhận baseline + đánh giá? Có dữ liệu nhãn hợp lệ không? Có cần iOS/cloud sau MVP? Ngân sách và thời hạn? Tên sản phẩm chính thức? Các quyết định hiện tại: Android APK trước (yêu cầu người dùng), Việt Nam/VND, native Kotlin, local-first, notification actions, 1–2 adapter đầu tiên (đề xuất cần xác nhận).

## 18. Tài liệu tham khảo kỹ thuật chính thức

Tra cứu ngày 26/12/2026; kiểm tra lại trước triển khai vì API và chính sách thay đổi.

- Android NotificationListenerService: https://developer.android.com/reference/android/service/notification/NotificationListenerService
- Android tạo thông báo và actions: https://developer.android.com/develop/ui/compose/notifications/create-notification
- Android giới hạn khởi chạy activity từ nền: https://developer.android.com/guide/components/activities/secure-bal
- Android thông báo nhạy thời gian: https://developer.android.com/develop/ui/views/notifications/time-sensitive
- Google Play quyền/API truy cập dữ liệu nhạy cảm: https://support.google.com/googleplay/android-developer/answer/16558241
- Google Play chính sách quyền SMS/Call Log: https://support.google.com/googleplay/android-developer/answer/10208820

## 19. Prompt khởi động có thể gửi Codex

> Hãy đọc toàn bộ AI_Finance_Assistant_Project_Spec.md trong workspace. Đây là tài liệu yêu cầu và thiết kế đề xuất, không phải mã nguồn đã triển khai. Kiểm tra repository và môi trường, phân tích rủi ro, đề xuất kế hoạch theo từng commit/task và các test bắt buộc. Ưu tiên PoC Android NotificationListenerService + notification action với dữ liệu giả lập, sau đó kiểm chứng một ngân hàng thật do tôi chọn. Dùng Kotlin/Compose/local-first nếu không có lý do kỹ thuật rõ ràng để thay đổi. Không thu OTP, SMS, thông tin đăng nhập; không đọc màn hình hoặc vượt quyền Android; không gửi dữ liệu tài chính ra ngoài. Đừng tự bịa package ID, mẫu notification hoặc kết quả kiểm thử. Báo rõ các giả định, blocker, file thay đổi và lệnh build/test thực tế. Chỉ sau khi PoC đạt yêu cầu mới chuyển sang các giai đoạn MVP. Nếu workspace trống, đề xuất cấu trúc tối thiểu và scaffold phù hợp, không xây cloud hay toàn bộ tính năng nâng cao ngay.

---

**Kết luận:** thành công của dự án phụ thuộc trước hết vào việc phát hiện giao dịch đủ tin cậy, giảm thao tác người dùng và bảo vệ dữ liệu. AI làm tăng giá trị qua phân loại cá nhân hóa và diễn giải tài chính; không thay thế việc xác minh số tiền, trạng thái giao dịch hoặc sự đồng ý của người dùng.
