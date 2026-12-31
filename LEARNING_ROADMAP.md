# Lộ trình tự học & nâng cấp bản thân trên dự án VanDinhProject

File này dành cho việc **tự học**, không phải task để AI làm hộ. Mỗi mục đã được soát lại
dựa trên code thật của dự án (không phải lý thuyết chung chung) — có trỏ tới đúng file/class
cần đọc trước khi bắt tay vào.

Cách dùng: tick `[x]` khi xong. Không cần làm theo đúng thứ tự tuyệt đối, nhưng Tier 1 nên
xong trước Tier 2/3 vì nó là nền cho các phần sau.

---

## 0. Quy trình bắt buộc trước khi code BẤT KỲ feature nào

Đây là phần quan trọng nhất của file này — áp dụng cho mọi mục bên dưới, không riêng gì
feature mới. Mục tiêu: luyện tư duy thiết kế, không phải luyện gõ code nhanh.

### Bước 1 — User story (2-3 câu)
```
Là [vai trò], tôi muốn [hành động], để [giá trị đạt được].
```
Nếu không viết nổi câu này rõ ràng, nghĩa là bạn chưa hiểu feature đủ để bắt đầu code.

### Bước 2 — Tự đặt câu hỏi phỏng vấn cho chính mình (tập "interview trong đầu")
Trước khi code, viết ra giấy **3-5 câu hỏi** mà một interviewer khó tính sẽ hỏi về đúng
feature này. Ví dụ mẫu (tự thay theo feature thật):
- "Tại sao chọn cách này mà không phải cách kia? Có phương án nào khác không?"
- "Nếu bảng này có 10 triệu dòng, query này có còn nhanh không?"
- "2 request chạy đồng thời vào đây thì chuyện gì xảy ra?"
- "Nếu traffic tăng 10x, chỗ nào vỡ trước tiên?"
- "Nếu phải rollback tính năng này sau khi đã có dữ liệu thật, có dễ không?"

Code xong, tự trả lời lại đúng 5 câu đó. Câu nào trả lời ấp úng = chỗ đó bạn hiểu chưa sâu,
quay lại học thêm. Đây là cách luyện "phản xạ phỏng vấn" rẻ nhất vì câu hỏi đến từ chính
code của bạn, không phải ngân hàng câu hỏi chung chung trên mạng.

### Bước 3 — Vẽ diagram (bắt buộc, kể cả feature nhỏ)
Quy tắc: **nếu không vẽ nổi sequence diagram một cách tự tin, nghĩa là chưa hiểu đủ để code.**
Không cần đẹp, không cần tool xịn — 5-10 phút là đủ cho 1 feature nhỏ.

- **ERD** (phần thay đổi): bảng/cột nào thêm, sửa, hay chỉ đọc.
- **Sequence diagram**: happy path + ít nhất 1 nhánh lỗi/edge case thực sự có thể xảy ra
  (không phải nhánh lỗi tưởng tượng cho có).
- **State diagram** (chỉ khi feature có vòng đời trạng thái — order, payment, return...):
  liệt kê rõ transition nào hợp lệ, transition nào bị cấm. Việc này sẽ tự lộ ra lỗ hổng
  nghiệp vụ ngay ở khâu thiết kế, trước khi viết dòng code đầu tiên (ví dụ: nếu vẽ state
  diagram cho `OrderStatus` ngay từ đầu, sẽ tự thấy thiếu trạng thái `Shipped/Delivered`).

Công cụ khuyên dùng: **Mermaid** (```mermaid``` block trong file `.md`) thay vì vẽ tay hay
Figma rời rạc — lý do thực tế: diff được trong git, GitHub/GitLab tự render, không cần link
ngoài dễ thất lạc. Lưu diagram cùng thư mục với code (`feature/<module>/docs/` hoặc
`BE/docs/diagrams/`).

### Bước 4 — Viết API contract trước khi code
Viết request/response DTO (field, type, required/optional) trước khi implement logic.
Contract-first giúp bạn phát hiện thiếu field/sai kiểu dữ liệu sớm, rẻ hơn nhiều so với phát
hiện lúc FE đã code xong và gọi API bị lệch.

### Bước 5 — Cân đo trade-off bằng bảng, không bằng cảm tính
Với mọi quyết định kỹ thuật không hiển nhiên (chọn pattern nào, đồng bộ hay bất đồng bộ,
cache hay không cache, optimistic hay pessimistic lock...), viết ra bảng:

| Phương án | Ưu điểm | Nhược điểm | Khi nào nên chọn |
|---|---|---|---|
| A | ... | ... | ... |
| B | ... | ... | ... |

Luôn tự hỏi thêm 2 câu:
- **Chi phí nếu chọn sai là gì?** (dễ sửa lại sau, hay đã có dữ liệu thật thì rất khó đảo ngược?)
- **Quyết định này có đảo ngược được không?** Nếu đảo ngược dễ → cứ chọn nhanh, thử rồi sửa.
  Nếu khó đảo ngược (schema, API contract public, migration dữ liệu lớn) → đáng để suy nghĩ
  kỹ hơn, hỏi thêm người khác trước khi làm.

Viết bảng này ra **bắt buộc**, kể cả khi bạn "đã biết đáp án" trong đầu — việc viết ra buộc
bạn phải lý giải tường minh thay vì theo cảm tính, và đây chính xác là thứ phỏng vấn system
design kiểm tra.

### Bước 6 — Liệt kê edge case trước khi code
Checklist tối thiểu nên tự hỏi cho mọi feature:
- Input rỗng/null/âm thì sao?
- 2 request đồng thời vào cùng 1 resource thì sao? (race condition)
- Request thứ 2 giống hệt request đầu (double-click, client retry) thì có bị lặp tác vụ không?
  (idempotency)
- Trạng thái hiện tại không hợp lệ để thực hiện hành động này thì sao? (double-approve,
  double-cancel...)
- Nếu một bước giữa chừng lỗi (network đứt, DB timeout) thì dữ liệu có bị kẹt nửa vời không?

### Bước 7 — Viết ADR ngắn (Architecture Decision Record)
Sau khi quyết định xong, lưu lại quyết định bằng 1 file ngắn, template:

```markdown
# ADR-00X: <Tên quyết định>

## Bối cảnh (Context)
Vấn đề cần giải quyết là gì, tại sao phát sinh.

## Quyết định (Decision)
Chọn phương án nào.

## Vì sao (Rationale)
Bảng trade-off ở Bước 5, tóm tắt lại lý do chọn.

## Hệ quả (Consequences)
Cái gì tốt lên, cái gì phải đánh đổi, nợ kỹ thuật (nếu có) để lại cho tương lai.
```

Lưu vào `BE/docs/decisions/000X-ten-quyet-dinh.md`, đánh số tăng dần. Đây là thứ **miễn phí
để làm** (chỉ tốn 10-15 phút viết lại điều bạn đã nghĩ) nhưng là tín hiệu rõ ràng nhất phân
biệt "làm được feature" với "hiểu vì sao mình làm vậy" khi người khác đọc code của bạn.

### Bước 8 — Chỉ bây giờ mới code

---

## Tier 1 — Nền tảng (làm trước, giá trị học cao nhất)

### Redis (server đã có sẵn)
- [ ] **JWT blacklist chuyển từ Postgres sang Redis.** Đọc `feature/auth/.../AuthService.java`
      (`isBlacklisted`/`blacklistToken`) và `TokenIntrospectorImpl.java` trước. Hiện mỗi
      request đã auth đều query Postgres (`InvalidatedTokenRepository.existsById`) — thay
      bằng `SET jwtId "" EX <remainingTTL>`, tự hết hạn, không cần job dọn bảng.
- [ ] **Cache danh sách sản phẩm/category/supplier** (cache-aside pattern). Khó nhất không
      phải là set cache, mà là **invalidate đúng lúc** khi có create/update/delete/import
      Excel — tự thiết kế key pattern và chiến lược invalidate.
- [ ] **Distributed lock chống oversell khi duyệt đơn.** Đọc kỹ
      `feature/order/.../OrderService.handleApproveOrder()` — đoạn trừ kho hiện tại là
      check-then-act, không có lock. `ProductVariant` đã có `@Version` nhưng
      `OptimisticLockException` chưa được catch/retry ở đâu cả. Tự viết test mô phỏng 2
      thread cùng approve 2 đơn khác nhau cho cùng 1 variant sắp hết hàng, chứng minh bug
      trước khi fix, rồi fix bằng Redisson `RLock` hoặc retry có backoff.
- [ ] **Rate limit đăng nhập** chống brute-force, dùng Redis `INCR` + `EXPIRE` theo
      username/IP, hoặc Bucket4j-redis.

### Testing (khoảng trống lớn nhất hiện tại — chỉ có 3 file test toàn backend)
- [ ] Unit test service layer bằng Mockito — bắt đầu từ `OrderService.approveOrder`
      (case double-approve, case insufficient stock) và `ProductImportService` (case PATCH
      giữ nguyên giá trị cũ khi cell Excel trống — logic này khá tinh vi, đáng test kỹ).
- [ ] Integration test bằng **Testcontainers** (Postgres thật trong container). Bạn đã quen
      pattern "clone DB test thủ công" (`CREATE DATABASE ... TEMPLATE ...`) qua các phiên làm
      việc trước — Testcontainers tự động hoá đúng việc đó trong CI, đáng học.

### Vòng đời đơn hàng & SOLID/pattern thực hành trên code thật
- [ ] Refactor `ProductSelfTypeService` (switch-case theo `productType`) sang **Strategy
      Pattern**: interface `ProductTypeHandler`, 3 implementation (Paint/Tool/Chemical),
      inject bằng `Map<ProducType, ProductTypeHandler>` qua Spring. Thêm loại sản phẩm mới =
      thêm class mới, không sửa code cũ → tự chứng minh Open/Closed Principle bằng tay.
- [ ] Đọc lại `ImportableExcel` (đã là Strategy pattern có sẵn) — tự vẽ class diagram và viết
      ra lý do tại sao nó tuân theo Strategy + Interface Segregation. Nhận diện pattern mình
      *đã* dùng là kỹ năng khác hẳn việc chép pattern có sẵn.
- [ ] So sánh `PaymentInternalServiceImpl.validateTransition()` (đã check trạng thái cuối,
      khá sạch) với cách `OrderService.approveOrder()` check thủ công
      (`if status != Pending throw`) — 2 state machine viết trùng lặp logic. Trừu tượng hoá
      thành 1 `StateMachine<S>` generic dùng chung cho `OrderStatus` và `PaymentMethodStatus`.

---

## Tier 2 — Hoàn thiện nghiệp vụ e-commerce

- [ ] **Mã giảm giá cấp đơn hàng** (voucher/coupon) — validate hạn dùng, số lần dùng, giá trị
      đơn tối thiểu. Luyện validation chain + idempotency (áp mã 2 lần không cộng dồn).
- [ ] **Đánh giá/rating sản phẩm** sau khi nhận hàng — lặp lại đúng pattern aggregate-count
      vừa làm cho product (`onlineVariantCount`/`lowStockCount`) và user
      (`orderCount`/`totalSpent`) để củng cố kỹ năng batch-query tránh N+1.
- [ ] **Mở rộng `OrderStatus`**: thêm `Shipped`/`Delivered` thay vì chỉ
      `Pending/Approved/Canceled`. Vẽ state diagram trước (xem Bước 0.3) để tự liệt kê hết
      transition hợp lệ.
- [ ] **Đổi trả/hoàn tiền phía KHÁCH HÀNG** — lưu ý: `StockReturn` hiện tại gắn với
      `PurchaseOrderItem` (hàng trả NHÀ CUNG CẤP), và `ReturnReason`
      (`EXPIRED/DEFECTIVE/WRONG_PRODUCT/OUT_ORDER`) toàn lý do phía nhập hàng — đây là gap
      thật, không phải thứ có sẵn mà tưởng thiếu. Thiết kế luồng mới: khách yêu cầu trả →
      admin duyệt/từ chối → hoàn tiền.
- [ ] **Phí vận chuyển** theo khu vực/khối lượng (rule-based, chưa cần tích hợp GHN/GHTK
      thật) — bài tập Strategy pattern khác (mỗi phương thức ship 1 class tính phí).
- [ ] **Sổ địa chỉ** — `User` hiện chỉ có 1 `userAddress`, chưa hỗ trợ nhiều địa chỉ giao hàng.
- [ ] **Hoá đơn PDF** cho đơn hàng — tái dùng kinh nghiệm export PDF đã có ở
      `ExportPurchaseOrderPdfFile`/diary.

### Payment gateway thật
- [ ] Tích hợp lại VNPay/Momo **sandbox thật** cho `feature:payment`/`feature:order` (code cũ
      chỉ còn ở dead code `BE/src/main/java/com/example/managementapi`, không compile, và bị
      comment lại ở `confirmOrderByUser`). Trọng tâm: ký/verify signature, xử lý webhook/IPN
      **idempotent** (cổng thanh toán có thể gọi callback nhiều lần cho cùng 1 giao dịch).

### Scheduled jobs
- [ ] Job tự huỷ đơn `Pending` quá hạn chưa thanh toán.
- [ ] Job cảnh báo tồn kho thấp hàng ngày (dùng `lowStockCount` đã thêm).
- [ ] Nếu sau này chạy nhiều instance: học **ShedLock** (dùng Redis) để đảm bảo job không
      chạy trùng ở nhiều instance cùng lúc.

### Search (quyết định đã cân nhắc ở phiên trước)
- [ ] Tắt Elasticsearch (giữ nguyên code, thêm feature flag) nếu server không đủ tài nguyên.
- [ ] Viết implementation thay thế bằng Postgres full-text search (`tsvector` + `GIN` +
      `pg_trgm` cho fuzzy search, `ts_rank` để xếp hạng) — swap vào đúng chỗ
      `GlobalSearchRepository`/`GlobalSearchService` đã tách sẵn, không đổi contract gọi vào.
- [ ] Viết ADR (xem Bước 0.7) cho quyết định này — đây là ví dụ thật, rất đáng kể lại khi
      phỏng vấn.

---

## Tier 3 — Tăng trưởng/giữ chân khách (làm sau khi Tier 1-2 chắc)

- [ ] Flash sale / khuyến mãi giới hạn thời gian + số lượng — ghép với Redis (giữ chỗ tồn
      kho tạm bằng key có TTL, tránh oversell khi sale).
- [ ] Gợi ý sản phẩm liên quan ("mua cùng", "cũng đã xem") — bắt đầu bằng query co-occurrence
      đơn giản trong SQL, chưa cần ML.
- [ ] Nhắc giỏ hàng bị bỏ quên (scheduled job + notification).
- [ ] Observability: Micrometer + Prometheus đo latency/cache hit rate; request-id/
      correlation-id xuyên suốt log giữa các module.

---

## Giữ hồ sơ "kỹ sư thật" — không chỉ là tính năng

- [ ] Tạo `BE/docs/decisions/` lưu các ADR theo template ở Bước 0.7. Bắt đầu bằng việc viết
      lại (hồi tưởng) các quyết định đã có trong phiên làm việc trước: bug MapStruct
      `@AfterMapping` không được gọi, PATCH-semantics khi import Excel, quyết định tắt ES.
- [ ] Giữ 1 file (hoặc mở rộng mục trên) liệt kê **bug thật đã tự tìm ra và sửa**, kèm lý do:
      race condition duyệt đơn, bug `isLowStock` luôn `false` do Jackson tự bỏ tiền tố "is",
      bug hiển thị "null null" khi user không có tên. Một danh sách "bug tôi tìm thấy và tại
      sao" gây ấn tượng với interviewer hơn nhiều so với danh sách tính năng.

---

*File này là tài liệu tự học — tick dần theo tốc độ của bạn, không cần làm hết trước khi coi
là "xong". Khi 1 mục nào đó khiến bạn tự tin giải thích được cho người khác trong 2 phút mà
không cần nhìn code, coi như đã xong mục đó.*
