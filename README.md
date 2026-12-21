# Dragon Awakening – NeoForge 1.21.1 Mod (Blox Fruits Inspired)

Mod **Dragon Awakening** (`dragonawakening`) tái hiện trải nghiệm sử dụng **Dragon Fruit (Eastern & Western)** lấy cảm hứng từ Roblox Blox Fruits trên **Minecraft Java 1.21.1 (NeoForge + GeckoLib)**.

## 1. Thông tin kỹ thuật
- **Minecraft:** 1.21.1
- **Mod Loader:** NeoForge (`21.1.235`, `moddev` `2.0.140`)
- **Java:** 21
- **GeckoLib:** `4.7.6` (`geckolib-neoforge-1.21.1`)
- **Mod ID:** `dragonawakening`

## 2. Cách build thành file `.jar`
> **Lưu ý:** Môi trường tạo mã không có kết nối internet và không cài sẵn Java 21 / Gradle wrapper, vì vậy toàn bộ source code, model GeckoLib `.geo.json`, `.animation.json`, texture PNG, loot table và recipe đã được đóng gói sẵn sàng để build trực tiếp trên máy bạn.

1. Giải nén `dragonawakening-neoforge-1.21.1-src.zip`.
2. Cài đặt **JDK 21** (Eclipse Temurin / Adoptium) và đảm bảo có kết nối internet.
3. Mở terminal tại thư mục gốc `dragonawakening/` (nơi có `build.gradle`):
   - **Nếu có Gradle:** chạy `gradle build`
   - **Hoặc tạo Gradle Wrapper:** chạy `gradle wrapper` rồi `./gradlew build` (Windows: `gradlew.bat build`).
4. Lấy file `.jar` thành phẩm tại `build/libs/dragonawakening-1.0.0.jar` và chép vào thư mục `mods/` cùng với **`geckolib-neoforge-1.21.1-4.7.6.jar`**.

## 3. Hệ thống chính đã triển khai
- **3 Trạng thái:** Normal, Hybrid (Eastern/Western riêng), Full Dragon (Eastern thân rắn 10 đốt có vòng năng lượng, **không cánh**; Western thân cơ bắp có 2 cánh dơi đa khớp & khe dung nham).
- **2 Thanh Fury:** Orange Fury (tự hồi ở dạng thường, dùng lên Hybrid) & Red Fury (tăng khi gây sát thương, dùng lên Full Dragon).
- **Bộ kỹ năng (phím mặc định):**
  - `Chuột trái` – M1 (Normal 3 hit / Hybrid 5 hit / Dragon phun lửa liên tục)
  - `Z` – Heatwave Cannon (giữ để tích lực; Eastern đổi sang tia tím khi đầy lực)
  - `X` – Infernal Pincer (Eastern lao xoắn ốc; Western 6 nhát chém plasma)
  - `C` – Scorching Downfall (mưa thiên thạch / plasma)
  - `V` – Imperial Evolution (biến hình có hoạt ảnh & âm thanh)
  - `F` – Draconic Soar (bay lao nhanh)
- **Năng lực phụ trợ:**
  - `R` – Soru / Flash Step (dịch chuyển an toàn không xuyên tường, để lại dư ảnh)
  - `J` – Armament Haki (5 cấp độ, tăng sát thương & phòng thủ, phủ aura lên cả model rồng)
  - `K` – Observation Haki (lượt né có giới hạn tự hồi + flash cảnh báo)
- **Mastery & Dragon Saddle:**
  - Mở khóa theo mốc Mastery (`1 / 75 / 150 / 250 / 350 / 500`).
  - Mastery `500` mở khóa **Dragon Saddle**: Eastern chở tối đa **4**, Western chở tối đa **5** người chơi. Nhấn `Shift` để xuống; bật/tắt quyền cưỡi trong menu `G`.
- **Dragon Skins (`G`):** 5 skin độc lập cho Eastern và 5 skin cho Western, bao gồm **Chromatic** đổi màu RGB trực tiếp không cần biến hình lại.
- **Survival Acquisition (Mục XV):**
  - `eastern_dragon_fruit` tại **Eastern Dragon Shrine** (Jungle / Bamboo Jungle), boss **Eastern Dragon Guardian** bảo vệ (lần đầu 100% drop, các lần sau theo tỷ lệ cấu hình).
  - `western_dragon_fruit` tại **Western Dragon Nest** (Nether: Basalt Deltas / Crimson Forest), boss **Western Dragon Guardian** bảo vệ (lần đầu 100% drop).
  - **Không thể craft trực tiếp** hai loại trái.
  - Có thể craft **Eastern Shrine Locator** và **Western Nest Locator** để dò tìm công trình gần nhất (hỗ trợ cả thế giới cũ & mới nhờ `SavedData`).

## 4. Lệnh quản trị kiểm thử (`/dragon`)
- `/dragon give` — Nhận Trái Rồng chọn hệ
- `/dragon reset` — Reset năng lực
- `/dragon variant eastern|western` — Đổi biến thể
- `/dragon form normal|hybrid|full` — Biến hình nhanh
- `/dragon mastery <0-600>` — Chỉnh Mastery
- `/dragon fury <0-100>` — Chỉnh cả 2 thanh Fury
- `/dragon haki <1-5>` — Chỉnh cấp Armament Haki
- `/dragon spawnshrine` — Triệu hồi Eastern Dragon Shrine tại vị trí đứng
- `/dragon spawnnest` — Triệu hồi Western Dragon Nest tại vị trí đứng
