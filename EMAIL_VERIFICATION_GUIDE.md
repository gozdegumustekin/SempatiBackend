# Email Verification API Kullanım Kılavuzu

## 📋 İçindekiler
1. [Kullanıcı Kaydı](#1-kullanıcı-kaydı)
2. [Email Doğrulama Kodu Gönderme](#2-email-doğrulama-kodu-gönderme)
3. [Email Doğrulama](#3-email-doğrulama)
4. [Giriş Yapma](#4-giriş-yapma)
5. [Doğrulama Durumu Kontrol](#5-doğrulama-durumu-kontrol)

---

## 1. Kullanıcı Kaydı

### Endpoint
```
POST /api/auth/register
```

### Request Body
```json
{
  "name": "Ahmet",
  "surname": "Yılmaz",
  "email": "ahmet@example.com",
  "phone": "5551234567",
  "password": "SecurePass123"
}
```

### Response (Success)
```json
{
  "status": 200,
  "payload": {
    "id": 1,
    "name": "Ahmet",
    "surname": "Yılmaz",
    "email": "ahmet@example.com",
    "phone": "5551234567"
  },
  "error": null
}
```

### Notlar
- Kayıt başarılı olduğunda otomatik olarak email adresine 6 haneli doğrulama kodu gönderilir
- Kullanıcı henüz giriş yapamaz (email doğrulanması gerekir)
- Kod 15 dakika süreyle geçerlidir

---

## 2. Email Doğrulama Kodu Gönderme

Eğer kod gelmemişse veya süresi dolmuşsa tekrar kod isteyebilirsiniz.

### Endpoint
```
POST /api/verification/send-code
```

### Request Body
```json
{
  "email": "ahmet@example.com"
}
```

### Response (Success)
```json
{
  "status": 200,
  "payload": "Doğrulama kodu email adresinize gönderildi. Lütfen email kutunuzu kontrol edin.",
  "error": null
}
```

### Response (Error - Too Many Requests)
```json
{
  "status": 400,
  "payload": null,
  "error": {
    "exception": {
      "path": "/api/verification/send-code",
      "createTime": "2025-10-29T20:00:00",
      "hostName": "localhost",
      "message": "BAD_REQUEST : Lütfen 5 dakika bekleyip tekrar deneyin."
    },
    "code": 400
  }
}
```

### Notlar
- Spam önleme için 5 dakikada bir kod gönderilebilir
- Her yeni kod öncekini geçersiz kılar
- Email spam klasörünü kontrol edin

---

## 3. Email Doğrulama

### Endpoint
```
POST /api/verification/verify-code
```

### Request Body
```json
{
  "email": "ahmet@example.com",
  "verificationCode": "123456"
}
```

### Response (Success)
```json
{
  "status": 200,
  "payload": "Email adresiniz başarıyla doğrulandı! Artık hesabınızı kullanabilirsiniz.",
  "error": null
}
```

### Response (Error - Invalid Code)
```json
{
  "status": 400,
  "payload": null,
  "error": {
    "exception": {
      "path": "/api/verification/verify-code",
      "createTime": "2025-10-29T20:00:00",
      "hostName": "localhost",
      "message": "BAD_REQUEST : Geçersiz doğrulama kodu."
    },
    "code": 400
  }
}
```

### Response (Error - Expired Code)
```json
{
  "status": 400,
  "payload": null,
  "error": {
    "exception": {
      "path": "/api/verification/verify-code",
      "createTime": "2025-10-29T20:00:00",
      "hostName": "localhost",
      "message": "BAD_REQUEST : Doğrulama kodunun süresi dolmuş. Lütfen yeni bir kod isteyin."
    },
    "code": 400
  }
}
```

### Notlar
- Doğrulama başarılı olduğunda hesap aktive edilir
- Hoşgeldin emaili otomatik gönderilir
- Artık giriş yapılabilir

---

## 4. Giriş Yapma

### Endpoint
```
POST /api/auth/login
```

### Request Body
```json
{
  "email": "ahmet@example.com",
  "password": "SecurePass123"
}
```

### Response (Success)
```json
{
  "status": 200,
  "payload": {
    "user": {
      "id": 1,
      "name": "Ahmet",
      "surname": "Yılmaz",
      "email": "ahmet@example.com",
      "phone": "5551234567"
    },
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer"
  },
  "error": null
}
```

### Response (Error - Email Not Verified)
```json
{
  "status": 400,
  "payload": null,
  "error": {
    "exception": {
      "path": "/api/auth/login",
      "createTime": "2025-10-29T20:00:00",
      "hostName": "localhost",
      "message": "FORBIDDEN_ERROR : Email adresiniz doğrulanmamış. Lütfen email adresinize gönderilen doğrulama kodunu girin."
    },
    "code": 403
  }
}
```

### Notlar
- Email doğrulanmadan giriş yapılamaz
- Access token 2 saat geçerlidir
- Refresh token 7 gün geçerlidir

---

## 5. Doğrulama Durumu Kontrol

### Endpoint
```
GET /api/verification/check-status/{email}
```

### Example Request
```
GET /api/verification/check-status/ahmet@example.com
```

### Response (Verified)
```json
{
  "status": 200,
  "payload": true,
  "error": null
}
```

### Response (Not Verified)
```json
{
  "status": 200,
  "payload": false,
  "error": null
}
```

---

## 🔄 Tam Kullanım Senaryosu

### Senaryo: Yeni Kullanıcı Kaydı ve Aktivasyon

#### 1. Kullanıcı Kayıt Olur
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ahmet",
    "surname": "Yılmaz",
    "email": "ahmet@example.com",
    "phone": "5551234567",
    "password": "SecurePass123"
  }'
```

#### 2. Email'ine 6 Haneli Kod Gelir
```
Konu: SemPati - Email Doğrulama Kodu

Merhaba,

SemPati hesabınızı aktive etmek için aşağıdaki 6 haneli doğrulama kodunu kullanın:

╔════════════╗
║   582394   ║
╚════════════╝

Bu kod 15 dakika süreyle geçerlidir.
```

#### 3. Kullanıcı Kodu Girer
```bash
curl -X POST http://localhost:8080/api/verification/verify-code \
  -H "Content-Type: application/json" \
  -d '{
    "email": "ahmet@example.com",
    "verificationCode": "582394"
  }'
```

#### 4. Hesap Aktive Olur ve Hoşgeldin Emaili Gelir
```
Konu: SemPati'ye Hoş Geldiniz!

Merhaba Ahmet,

SemPati ailesine katıldığınız için teşekkür ederiz! 🎉

Email adresiniz başarıyla doğrulandı ve hesabınız aktif durumda.
...
```

#### 5. Artık Giriş Yapabilir
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "ahmet@example.com",
    "password": "SecurePass123"
  }'
```

---

## 🚨 Hata Durumları ve Çözümleri

### Email Gelmiyor
**Sorun:** Doğrulama kodu email'e gelmiyor
**Çözüm:**
1. Spam/Junk klasörünü kontrol edin
2. Email adresini doğru yazdığınızdan emin olun
3. Mail server ayarlarını kontrol edin (SMTP credentials)
4. Logs'da hata var mı kontrol edin

### Kod Süresi Doldu
**Sorun:** 15 dakika içinde kod girilmedi
**Çözüm:**
```bash
# Yeni kod isteyin
curl -X POST http://localhost:8080/api/verification/send-code \
  -H "Content-Type: application/json" \
  -d '{"email": "ahmet@example.com"}'
```

### Çok Sık Kod İsteme
**Sorun:** "5 dakika bekleyip tekrar deneyin" hatası
**Çözüm:** 5 dakika bekleyin veya eski kodu kullanın (hala geçerliyse)

### Yanlış Kod
**Sorun:** "Geçersiz doğrulama kodu" hatası
**Çözüm:**
1. Email'deki kodu dikkatle kontrol edin
2. Boşluk veya özel karakter eklememişsiniz emin olun
3. En son gelen kodu kullanın (eski kodlar geçersizdir)

---

## 🛡️ Güvenlik Notları

1. **Rate Limiting:** 5 dakikada bir kod gönderilebilir
2. **Code Expiry:** Kodlar 15 dakika sonra otomatik iptal olur
3. **Single Use:** Her kod sadece bir kez kullanılabilir
4. **Auto Cleanup:** Eski kodlar günlük olarak temizlenir
5. **Password Hashing:** Şifreler BCrypt ile hashlenir
6. **JWT Security:** Token'lar güvenli secret key ile imzalanır

---

## 📱 Frontend Entegrasyon Örneği

### React/JavaScript Örneği

```javascript
// 1. Kayıt
async function register(userData) {
  const response = await fetch('http://localhost:8080/api/auth/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(userData)
  });
  return response.json();
}

// 2. Kod Doğrulama
async function verifyCode(email, code) {
  const response = await fetch('http://localhost:8080/api/verification/verify-code', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, verificationCode: code })
  });
  return response.json();
}

// 3. Giriş
async function login(email, password) {
  const response = await fetch('http://localhost:8080/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  });
  const data = await response.json();
  
  if (data.status === 200) {
    // Token'ı sakla
    localStorage.setItem('accessToken', data.payload.accessToken);
    localStorage.setItem('refreshToken', data.payload.refreshToken);
  }
  
  return data;
}

// Kullanım
await register({
  name: "Ahmet",
  surname: "Yılmaz",
  email: "ahmet@example.com",
  phone: "5551234567",
  password: "SecurePass123"
});

await verifyCode("ahmet@example.com", "123456");
await login("ahmet@example.com", "SecurePass123");
```

---

## 📊 Database Schema

```sql
-- users tablosu
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    surname VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email_verified BOOLEAN DEFAULT FALSE,
    enabled BOOLEAN DEFAULT FALSE
);

-- email_verifications tablosu
CREATE TABLE email_verifications (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    verification_code VARCHAR(6) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    verified BOOLEAN DEFAULT FALSE,
    verified_at TIMESTAMP
);
```

---

## 🎯 Testing Checklist

- [ ] Kullanıcı kaydı yapılabiliyor
- [ ] Email doğrulama kodu geliyor
- [ ] Kod doğrulama çalışıyor
- [ ] Hoşgeldin emaili geliyor
- [ ] Email doğrulanmadan giriş engelleniyor
- [ ] Email doğrulandıktan sonra giriş yapılabiliyor
- [ ] Rate limiting çalışıyor (5 dakika)
- [ ] Kod expiry çalışıyor (15 dakika)
- [ ] Yanlış kod reddediliyor
- [ ] Kullanılmış kod tekrar kullanılamıyor