# XinNghiPhep - Docker va Render

Project nay giu nguyen flow JSP/Servlet + Maven WAR + Tomcat. Phan bo sung chi tap trung vao deploy co ban de de doc, de demo va de bao tri sau nay.

## 1. Chay local bang Docker

1. Tao file `.env` tu `.env.example`.
2. Chinh `DB_PASSWORD`, `MAIL_FROM`, `MAIL_APP_PASSWORD` neu can.
3. Chay:

```powershell
docker compose up --build
```

4. Mo app tai `http://localhost:8080`.

Ghi chu:

- SQL Server chay trong container `db`.
- Tomcat chay trong container `app`.
- App tu dong doc bien moi truong, nen khong can sua code khi doi may.
- Database `XinNghiPhep` se duoc tu tao khi container DB khoi dong.
- File `seed_sample_data.sql` van duoc giu rieng. Neu can du lieu mau, import thu cong vao SQL Server sau khi container DB da len.

## 2. Import du lieu mau vao SQL Server container

Neu muon seed du lieu cho demo:

```powershell
docker cp seed_sample_data.sql xinnghiphep-db:/seed_sample_data.sql
docker exec -it xinnghiphep-db /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "YourStrong@Passw0rd" -C -i /seed_sample_data.sql
```

Neu image SQL Server cua ban khong co `sqlcmd`, dung Azure Data Studio hoac SSMS ket noi vao `localhost,1433` va chay file SQL thu cong.

## 3. Deploy len Render

Repo da co san `render.yaml` de dung Render Blueprint:

- `xinnghiphep-app`: web service chay Docker/Tomcat
- `xinnghiphep-db`: private service chay SQL Server trong Docker

Trinh tu:

1. Day code len GitHub.
2. Vao Render, chon `New +` -> `Blueprint`.
3. Chon repo chua project.
4. Render se doc `render.yaml`.
5. Nhap cac secret:
   - `DB_PASSWORD`
   - `MSSQL_SA_PASSWORD`
   - `MAIL_FROM`
   - `MAIL_APP_PASSWORD`
6. Deploy.

Luu y quan trong:

- Web service co the de `free`, nhung SQL Server private service tren Render thuong can plan tra phi (`starter` tro len).
- App dang dung SQL Server, nen huong nay giu nguyen stack hien tai va it sua code nhat.
- Sau deploy, neu can du lieu demo, ban can seed DB tren service SQL Server.

## 4. Bien moi truong chinh

- `DB_URL`: neu co thi uu tien dung truc tiep chuoi ket noi nay
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`: dung khi khong khai bao `DB_URL`
- `DB_ENCRYPT`, `DB_TRUST_SERVER_CERTIFICATE`: tuy chinh cho SQL Server
- `HIBERNATE_DDL_AUTO`: mac dinh `update`
- `MAIL_FROM`, `MAIL_APP_PASSWORD`: phuc vu chuc nang quen mat khau

## 5. Vi sao cach nay phu hop voi project hien tai

- Khong doi controller, service, JSP hay flow nghiep vu.
- Van dong goi WAR bang Maven nhu project dang lam.
- Van chay Tomcat, chi doi cach cap config tu hard-code sang environment variables.
- Docker va Render duoc tach thanh file ha tang rieng, nen de hoc va de bao cao.

## 6. Bang lenh nhanh

| Muc dich | Lenh |
| --- | --- |
| Build va chay lai toan bo | `docker compose up --build` |
| Build va chay nen | `docker compose up --build -d` |
| Chay lai container da co | `docker compose up -d` |
| Dung man hinh log dang chay foreground | `Ctrl + C` |
| Dung va go container | `docker compose down` |
| Dung, go container va xoa volume DB | `docker compose down -v` |
| Xem container dang chay | `docker compose ps` |
| Xem log app | `docker compose logs app` |
| Xem log DB | `docker compose logs db` |
| Restart rieng app | `docker compose restart app` |
| Copy file SQL vao DB container | `docker cp seed_sample_data.sql xinnghiphep-db:/seed_sample_data.sql` |
| Import du lieu vao DB | `docker exec -it xinnghiphep-db /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "MatKhauDB" -C -d XinNghiPhep -i /seed_sample_data.sql` |
| Mo sqlcmd trong DB container | `docker exec -it xinnghiphep-db /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "MatKhauDB" -C -d XinNghiPhep` |

Ghi chu:

- Thay `MatKhauDB` bang gia tri `DB_PASSWORD` trong file `.env`.
- Neu doi cau truc DB hoac can reset trang thai sach, uu tien dung `docker compose down -v` truoc khi `up --build`.
- Database `XinNghiPhep` duoc tu tao khi DB container khoi dong lan dau, nhung du lieu mau thi van import tay.
