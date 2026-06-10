# Publishing to Maven Central

## Yêu cầu

- Tài khoản GitHub có quyền admin trên repo `surepay-one/surepay-java-sdk`
- Quyền quản lý DNS domain `surepay.one`

---

## Bước 1 — Tạo tài khoản Sonatype Central

1. Vào https://central.sonatype.com
2. Bấm **Sign In** → **Sign in with GitHub**
3. Authorize Sonatype với GitHub account của bạn

---

## Bước 2 — Verify namespace `one.surepay`

1. Sau khi login → bấm tên account góc trên phải → **View Namespaces**
2. Bấm **Add Namespace** → nhập `one.surepay` → **Submit**
3. Sonatype hiển thị một TXT record cần thêm vào DNS, dạng:

   ```
   Type : TXT
   Host : surepay.one
   Value: OSSRH-XXXXXXXXXX
   ```

4. Thêm record này vào DNS của `surepay.one` (tại nhà cung cấp domain)
5. Quay lại Sonatype → bấm **Verify Namespace** (chờ 5–15 phút cho DNS propagate)

---

## Bước 3 — Tạo User Token

1. Login Sonatype Central → bấm tên account → **View Account**
2. Bấm **Generate User Token**
3. Lưu lại hai giá trị:
   - **Username** → dùng làm `OSSRH_USERNAME`
   - **Password** → dùng làm `OSSRH_TOKEN`

---

## Bước 4 — Tạo GPG key

Chạy các lệnh sau trên máy local:

```bash
# 1. Tạo key — chọn RSA and RSA, 4096 bits, không expire
#    Name: SurePay
#    Email: dev@surepay.one
gpg --full-generate-key

# 2. Lấy KEY_ID (chuỗi 16 ký tự sau "rsa4096/")
gpg --list-secret-keys --keyid-format=long

# 3. Upload public key lên keyserver
gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>

# 4. Export private key — copy toàn bộ output kể cả dòng -----BEGIN/END-----
gpg --export-secret-keys --armor <KEY_ID>
```

---

## Bước 5 — Thêm GitHub Secrets

Vào repo **surepay-one/surepay-java-sdk** → **Settings → Secrets and variables → Actions** → **New repository secret**, thêm 4 secrets:

| Secret name           | Giá trị                                          |
|-----------------------|--------------------------------------------------|
| `OSSRH_USERNAME`      | Username từ Bước 3                               |
| `OSSRH_TOKEN`         | Password từ Bước 3                               |
| `MAVEN_GPG_PRIVATE_KEY` | Toàn bộ output của `gpg --export-secret-keys --armor` |
| `MAVEN_GPG_PASSPHRASE`  | Passphrase đặt khi tạo GPG key ở Bước 4         |

---

## Publish phiên bản mới

Sau khi setup xong, mỗi lần release chỉ cần push tag:

```bash
git tag v0.2.0
git push origin v0.2.0
```

GitHub Actions sẽ tự động build, sign, và deploy lên Maven Central.
Package live sau khoảng 10–30 phút tại https://central.sonatype.com/artifact/one.surepay/surepay-java-sdk

---

## Developer dùng SDK

Sau khi publish, developer chỉ cần thêm vào `pom.xml` — không cần token, không cần GitHub account:

```xml
<dependency>
  <groupId>one.surepay</groupId>
  <artifactId>surepay-java-sdk</artifactId>
  <version>0.1.0</version>
</dependency>
```
