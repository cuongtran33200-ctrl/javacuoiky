# Phiáº¿u khai bÃ¡o sá»­ dá»¥ng cÃ´ng cá»¥ AI
## Äá» tÃ i AJP201 â€” Ä11: Báº£ng xáº¿p háº¡ng giáº£i Ä‘áº¥u

**NhÃ³m:** [NhÃ³m XX]
**ThÃ nh viÃªn:**
- Tráº§n Viáº¿t CÆ°á»ng â€” Lá»›p 24CT1 â€” MSSV: [2451220025]
- Nguyá»…n XuÃ¢n CÃ´ng â€” Lá»›p 24CT1 â€” MSSV: [2451220003]

**Giáº£ng viÃªn hÆ°á»›ng dáº«n:** TS. Äá»— PhÃºc Háº£o

---

### 1. CÃ´ng cá»¥ AI Ä‘Ã£ sá»­ dá»¥ng

| CÃ´ng cá»¥ | Nguá»“n | Má»¥c Ä‘Ã­ch |
|---|---|---|
| XAI247 Code (GLM) | Trá»£ lÃ½ láº­p trÃ¬nh trong VS Code | LÃªn cáº¥u trÃºc dá»± Ã¡n, viáº¿t mÃ£, viáº¿t bÃ¡o cÃ¡o, giáº£i thÃ­ch |

NhÃ³m khÃ´ng sá»­ dá»¥ng cÃ´ng cá»¥ AI nÃ o khÃ¡c (khÃ´ng dÃ¹ng ChatGPT, Copilot, Gemini...)
trong quÃ¡ trÃ¬nh lÃ m Ä‘á»“ Ã¡n. Náº¿u cÃ³ thay Ä‘á»•i, nhÃ³m sáº½ bá»• sung vÃ o phiáº¿u nÃ y.

### 2. Pha sá»­ dá»¥ng

| Pha | DÃ¹ng AI | Vai trÃ² cá»§a AI | Vai trÃ² cá»§a nhÃ³m |
|---|---|---|---|
| Chá»n Ä‘á» vÃ  láº­p káº¿ hoáº¡ch | CÃ³ | Gá»£i Ã½ bÆ°á»›c lÃ m, Ã¡nh xáº¡ lá»‹ch 12 tuáº§n | Quyáº¿t Ä‘á»‹nh chá»n Ä11, thá»‘ng nháº¥t pháº¡m vi |
| Thiáº¿t káº¿ | CÃ³ | Äá» xuáº¥t báº£ng lá»‡nh, sÆ¡ Ä‘á»“ lá»›p, giao thá»©c | Xem xÃ©t, chá»‰nh sá»­a, chá»‘t thiáº¿t káº¿ |
| Viáº¿t mÃ£ nguá»“n | CÃ³ | Viáº¿t pháº§n lá»›n mÃ£ theo chá»‰ dáº«n | Äá»c hiá»ƒu, cháº¡y thá»­, sá»­a lá»—i, bá»• sung |
| Kiá»ƒm thá»­ | CÃ³ | Viáº¿t cÃ¡c ca kiá»ƒm thá»­ vÃ  cháº¡y thá»­ | Kiá»ƒm tra káº¿t quáº£, xÃ¡c nháº­n Ä‘Ãºng/sai |
| Viáº¿t bÃ¡o cÃ¡o LaTeX | CÃ³ | Soáº¡n ná»™i dung chÆ°Æ¡ng, váº½ sÆ¡ Ä‘á»“ TikZ | Äiá»n thÃ´ng tin nhÃ³m, Ä‘á»‘i chiáº¿u sá»‘ liá»‡u |
| Báº£o vá»‡ | KhÃ´ng | â€” | Tá»± chuáº©n bá»‹, khÃ´ng dÃ¹ng AI lÃºc báº£o vá»‡ |

### 3. Pháº§n tá»± viáº¿t vÃ  pháº§n cÃ³ há»— trá»£ AI

**Pháº§n nhÃ³m tá»± viáº¿t vÃ  hiá»ƒu rÃµ, cÃ³ thá»ƒ giáº£i thÃ­ch ngay táº¡i buá»•i báº£o vá»‡:**

- Quy táº¯c xáº¿p háº¡ng vÃ  lÃ½ do chá»n `thenComparing` Ä‘iá»ƒm â†’ hiá»‡u sá»‘ â†’ bÃ n tháº¯ng.
- Logic phÃ¡ Ä‘á»“ng háº¡ng báº±ng káº¿t quáº£ Ä‘á»‘i Ä‘áº§u (mini-table giá»¯a cÃ¡c Ä‘á»™i Ä‘á»“ng chá»‰ sá»‘).
- XÃ¡c thá»±c dá»¯ liá»‡u trong hÃ m táº¡o compact cá»§a record `Tran` (tá»‰ sá»‘ Ã¢m, cÃ¹ng Ä‘á»™i,
  tÃªn cÃ³ khoáº£ng tráº¯ng).
- CÃ¡ch Ä‘áº·t `synchronized` á»Ÿ má»©c thao tÃ¡c nghiá»‡p vá»¥ (nháº­p má»™t tráº­n) thay vÃ¬ má»©c
  tá»«ng trÆ°á»ng.
- LÃ½ do chá»n `CopyOnWriteArrayList` cho danh sÃ¡ch khÃ¡ch xem vÃ  khoÃ¡ riÃªng
  `khoaGui` khi phÃ¡t broadcast.
- Cáº¥u trÃºc gÃ³i vÃ  luá»“ng giao thá»©c: `WATCH`, `SUBMIT`, `STANDINGS`, `HISTORY`,
  `EXPORT`, `QUIT`.

**Pháº§n cÃ³ sá»± há»— trá»£ cá»§a AI nhÆ°ng nhÃ³m Ä‘Ã£ Ä‘á»c, hiá»ƒu vÃ  chá»‰nh sá»­a:**

- Lá»›p `MayChuBXH` vÃ  `PhienKhach` (server Ä‘a luá»“ng, broadcast).
- Lá»›p `LuuTru` (Ä‘á»c/ghi CSV báº±ng `try-with-resources`).
- Hai lá»›p kiá»ƒm thá»­ `TestXepHang`, `TestDongThoi`.
- Ná»™i dung cÃ¡c chÆ°Æ¡ng bÃ¡o cÃ¡o LaTeX.

### 4. Cam káº¿t

ChÃºng tÃ´i cam Ä‘oan hiá»ƒu toÃ n bá»™ mÃ£ nguá»“n Ä‘Ã£ ná»™p. Táº¡i buá»•i báº£o vá»‡, thÃ nh viÃªn
Ä‘Æ°á»£c giáº£ng viÃªn bá»‘c ngáº«u nhiÃªn sáº½ giáº£i thÃ­ch Ä‘Æ°á»£c Ä‘oáº¡n mÃ£ Ä‘Æ°á»£c yÃªu cáº§u vÃ  thá»±c
hiá»‡n Ä‘Æ°á»£c sá»­a chi tiáº¿t táº¡i chá»— (Ä‘á»•i tiÃªu chÃ­ sáº¯p xáº¿p, Ä‘á»•i sá»‘ luá»“ng, Ä‘á»•i cá»•ng)
trong thá»i gian quy Ä‘á»‹nh. Náº¿u khÃ´ng giáº£i thÃ­ch Ä‘Æ°á»£c, Ä‘iá»ƒm cÃ¡ nhÃ¢n cá»§a thÃ nh viÃªn
Ä‘Ã³ tá»‘i Ä‘a 50% Ä‘iá»ƒm nhÃ³m, theo quy Ä‘á»‹nh cá»§a há»c pháº§n.

**KÃ½ tÃªn:**

<br>

Tráº§n Viáº¿t CÆ°á»ng

<br>

Nguyá»…n XuÃ¢n CÃ´ng

*NgÃ y ____ thÃ¡ng ____ nÄƒm 2026*
