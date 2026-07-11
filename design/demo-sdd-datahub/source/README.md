# Source: demo-sdd-datahub

Drop tất cả tài liệu nghiệp vụ thô vào thư mục này trước khi chạy convert.

## Định dạng được hỗ trợ

| Extension | Xử lý |
|-----------|-------|
| `.docx` | Convert sang Markdown (pandoc) |
| `.txt` | Copy nguyên nội dung → `.md` |
| `.md` | Copy nguyên sang converted/ |
| `.pdf` | Extract text → `.md` (best-effort) |

## Cách dùng

1. Copy các file nghiệp vụ vào thư mục này
2. Chạy: `ngdangkietswe-convert-spec demo-sdd-datahub`
3. Review kết quả trong `design/demo-sdd-datahub/converted/`
4. Mở Claude Code, chạy skill: `/thinking-like-product-manager demo-sdd-datahub`

## Gợi ý loại tài liệu nên có

- [ ] BRD / PRD (Business/Product Requirement Document)
- [ ] Yêu cầu nghiệp vụ thô (internal requirement)
- [ ] Draft API design
- [ ] Database schema draft
- [ ] Sequence diagram (text/PlantUML)
- [ ] Wireframe description
- [ ] User stories draft
