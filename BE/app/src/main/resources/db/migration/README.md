# Flyway migrations

Flyway giờ là nguồn sự thật duy nhất cho schema - cả `dev` và `prod` đều chạy
`spring.jpa.hibernate.ddl-auto=validate` (xem `application-dev.properties` /
`application-prod.properties`). Hibernate không bao giờ tự tạo/sửa bảng nữa;
mọi thay đổi schema từ giờ phải đi qua 1 file migration ở đây.

## Việc đầu tiên cần làm (1 lần, trước khi deploy bản có Flyway này)

Database hiện tại (cả prod và các máy dev) đã có schema từ trước (do
`ddl-auto=update` tạo dần qua thời gian) nhưng Flyway chưa từng chạy ở đó.
`spring.flyway.baseline-on-migrate=true` + `baseline-version=1` (đã bật sẵn)
xử lý đúng việc này **miễn là** Flyway thấy schema không rỗng:

- Lần chạy đầu tiên của Flyway trên 1 DB **đã có bảng** → nó tự đánh dấu
  "version 1 coi như xong rồi", không chạy lại gì cả, rồi mới áp dụng các
  file migration mới hơn (V2 trở lên). Không cần làm gì thêm.
- Nhưng nếu ai đó tạo 1 DB **hoàn toàn trống** (máy dev mới, môi trường test
  mới...), Flyway sẽ không có gì để baseline, và vì chưa có file
  `V1__...sql` nào ở đây, bảng sẽ không được tạo → app crash ngay lúc
  Hibernate validate.

Nên việc khuyến nghị làm sớm (không bắt buộc ngay, nhưng nên làm để môi
trường mới có thể tạo DB từ con số 0): xuất schema thật từ production bằng
`pg_dump` rồi lưu thành `V1__baseline.sql` ở đây:

```bash
pg_dump --schema-only --no-owner --no-privileges -h <host> -U <user> <db> > V1__baseline.sql
```

Không nên tự sinh file này từ code entity hiện tại (Hibernate `update` chạy
nhiều năm có thể đã để lại khác biệt nhỏ mà entity không còn phản ánh đúng)
- `pg_dump` từ chính DB thật là nguồn chính xác duy nhất.

## Từ giờ về sau

Mỗi khi đổi entity (thêm cột, đổi kiểu, thêm bảng...), tạo 1 file mới:

```
V2__add_bank_transfer_note_to_payment.sql
V3__add_index_on_order_status.sql
```

Quy ước đặt tên: `V<số thứ tự tăng dần>__<mô_tả_ngắn>.sql`, số thứ tự không
được trùng hay giật lùi. Chạy thử migration trên 1 bản copy của DB trước khi
deploy thật.
