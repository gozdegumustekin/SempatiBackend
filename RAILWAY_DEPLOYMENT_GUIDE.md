# Railway Deployment Kılavuzu

## 1. Railway'e Projeyi Yükleyin

### GitHub üzerinden (Önerilen)
1. Projenizi GitHub'a push edin
2. Railway dashboard'a gidin (railway.app)
3. "New Project" -> "Deploy from GitHub repo" seçin
4. Repository'nizi seçin

### Manuel Deploy
1. Railway CLI'yi yükleyin: `npm i -g @railway/cli`
2. Proje dizininde: `railway login`
3. `railway init` ile projeyi başlatın
4. `railway up` ile deploy edin

## 2. PostgreSQL Veritabanı Ekleyin

1. Railway dashboard'da projenize tıklayın
2. "New" -> "Database" -> "Add PostgreSQL"
3. Veritabanı otomatik olarak oluşturulacak

## 3. Environment Variables Ayarlayın

Railway dashboard'da Variables sekmesine gidin ve şu değişkenleri ekleyin:

### Veritabanı (Otomatik eklenir)
```
DATABASE_URL=postgresql://...
```

### JWT Configuration
```
JWT_SECRET=O6V/P9T2IdG4qMiWsdzKI+5x2S8jrBgvgcLI6SQBeJI=
JWT_EXPIRATION=7200000
JWT_REFRESH_EXPIRATION=604800000
```

### Mail Configuration (Gmail örneği)
```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
```

**Önemli:** Gmail için App Password kullanmanız gerekir:
1. Google Account → Security → 2-Step Verification → App passwords
2. "Mail" ve "Other" seçin
3. Oluşturulan 16 haneli şifreyi `MAIL_PASSWORD` olarak kullanın

### Diğer Ayarlar
```
SHOW_SQL=false
LOG_LEVEL=INFO
APP_LOG_LEVEL=INFO
```

## 4. Gmail App Password Oluşturma

### Adım 1: 2-Step Verification Aktif Edin
1. https://myaccount.google.com/security
2. "2-Step Verification" açın

### Adım 2: App Password Oluşturun
1. https://myaccount.google.com/apppasswords
2. "Select app" → "Mail"
3. "Select device" → "Other" → "SemPati Backend"
4. "Generate" tıklayın
5. 16 haneli şifreyi kopyalayın ve `MAIL_PASSWORD` olarak kullanın

## 5. Railway Database URL Formatı

Railway otomatik olarak `DATABASE_URL` oluşturur, ancak formatı kontrol edin:

```
postgresql://username:password@host:port/database
```

Eğer farklı bir formattaysa (örneğin `postgres://`), `application.properties` dosyanızda düzeltin.

## 6. Build ve Deploy Ayarları

Railway otomatik olarak Maven projelerini algılar. Ancak özel ayarlar için `nixpacks.toml` veya `Dockerfile` ekleyebilirsiniz.

### Basit Nixpacks Örneği
Proje root'unda `nixpacks.toml` oluşturun:

```toml
[phases.build]
cmds = ["./mvnw clean package -DskipTests"]

[phases.start]
cmd = "java -jar target/*.jar"
```

## 7. Port Ayarları

Railway otomatik olarak `PORT` environment variable'ı sağlar. `application.properties` dosyanızda:

```properties
server.port=${PORT:8080}
```

## 8. Deployment Sonrası Kontroller

### 1. Logları Kontrol Edin
Railway dashboard'da "Deployments" → Son deployment → "View Logs"

### 2. Health Check
Projenizin URL'sine gidin (Railway tarafından sağlanır):
```
https://your-app.railway.app/swagger-ui/index.html
```

### 3. Database Migration
İlk deployment'ta tablolar otomatik oluşturulacak (`spring.jpa.hibernate.ddl-auto=update`)

## 9. Email Test Etme

### Test Endpoint'leri:
1. POST `/api/auth/register` - Yeni kullanıcı oluştur
2. Email gelecek (spam klasörünü kontrol edin)
3. POST `/api/verification/verify-code` - Kodu doğrula
4. POST `/api/auth/login` - Giriş yap

## 10. Sorun Giderme

### Email Gönderilmiyor
- Gmail App Password'ü kontrol edin
- 2-Step Verification aktif mi?
- Railway logs'da hata var mı?
- Spam/Junk klasörünü kontrol edin

### Database Bağlantı Hatası
- `DATABASE_URL` doğru mu?
- PostgreSQL servisi çalışıyor mu?
- Firewall kuralları (Railway otomatik halleder)

### Port Hatası
- `server.port=${PORT:8080}` ayarı var mı?
- Railway otomatik PORT atar, özel port ayarlamayın

## 11. Production Tavsiyeleri

### Güvenlik
1. `jwt.secret` için güçlü bir secret key kullanın
2. Database şifrelerini asla commit etmeyin
3. HTTPS kullanın (Railway otomatik sağlar)

### Performance
1. Connection pool ayarları:
```properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
```

2. Log seviyesini production'da düşürün:
```
SHOW_SQL=false
LOG_LEVEL=WARN
```

### Monitoring
1. Railway dashboard'da metrics izleyin
2. Error alertleri ayarlayın
3. Uptime monitoring (UptimeRobot, Pingdom vb.)

## 12. Custom Domain (Opsiyonel)

Railway dashboard'da:
1. Settings → Domains
2. "Add Domain"
3. DNS kayıtlarını ayarlayın

## 13. Faydalı Komutlar

```bash
# Railway CLI ile deploy
railway up

# Logs izleme
railway logs

# Environment variables listele
railway variables

# Database'e bağlan
railway connect
```

## 14. Maliyet Optimizasyonu

- Railway $5/ay'dan başlar
- Database kullanım göre ücretlendirilir
- Egress (çıkış trafiği) sınırlarını takip edin
- Idle resources'ları kapatın

## 15. Alternatif Email Servisleri

Gmail dışında kullanabileceğiniz servisler:

### SendGrid
```
MAIL_HOST=smtp.sendgrid.net
MAIL_PORT=587
MAIL_USERNAME=apikey
MAIL_PASSWORD=your-sendgrid-api-key
```

### AWS SES
```
MAIL_HOST=email-smtp.us-east-1.amazonaws.com
MAIL_PORT=587
MAIL_USERNAME=your-smtp-username
MAIL_PASSWORD=your-smtp-password
```

### Outlook/Office365
```
MAIL_HOST=smtp.office365.com
MAIL_PORT=587
MAIL_USERNAME=your-email@outlook.com
MAIL_PASSWORD=your-password
```