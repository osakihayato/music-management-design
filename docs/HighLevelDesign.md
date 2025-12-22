# 楽曲管理システム 基本設計（ユーザー別お気に入り対応）

## 画面設計（変更点詳細）

### 共通（新規）
- ユーザー選択 / ログイン画面（軽量）
  - 個人運用の場合：ユーザー選択で運用開始（既存 owner ユーザーを作成）。
  - 実運用ではトークン認証（JWT 等）を想定。

### 楽曲一覧画面（修正）
- 表示項目
  - 曲名、アーティスト名、アルバム名、ユーザーお気に入りマーク（userIsFavorite）
- 挙動
  - 表示は「表示中ユーザーのお気に入り状態」を反映
  - お気に入りトグルは表示中ユーザーの favorites を更新（POST/DELETE など）
- API 呼び出し
  - GET /songs 呼び出し時にユーザーコンテキスト（Authorization ヘッダまたは userId）を付与

### 楽曲登録画面（修正）
- isFavorite チェックボックスを削除（ユーザーごとの管理に移行）
- 必須：曲名、アーティスト名、アルバム名（同仕様）

### アルバム一覧画面（無変更）
- アルバム単位の表示はそのまま
- 楽曲数は global の楽曲数を表示

### お気に入り一覧画面（修正）
- 「表示中ユーザーのお気に入り楽曲」を表示
- API：GET /users/{userId}/favorites もしくは GET /me/favorites（認証あり）

---

## API 仕様（修正版）

共通事項：
- 多くのエンドポイントは「現在のユーザー」コンテキストを参照する。
- 認証がない場合は userId をクエリ/パス/ヘッダで渡せる（ただし改竄リスクあり。推奨は Authorization）。
- song オブジェクトに userIsFavorite:boolean を含める（呼び出しユーザーに対する値）。

### 1) 楽曲登録
- POST /songs
Request (JSON)
- songName：string（必須）
- artistName：string（必須）
- albumName：string（必須）
Response
- 201 Created
  - 登録された song オブジェクト（userIsFavorite は常に false または未設定）
- 400 Bad Request（必須項目不足）
- 409 Conflict（同一アルバム内で同名曲がある場合）

### 2) 楽曲一覧取得（ユーザーコンテキスト対応）
- GET /songs
Request
- クエリ:
  - album=アルバム名（任意）
  - userId=<id>（任意、認証がある場合不要）
- Authorization: Bearer <token>（任意）
Response
- 200 OK
  - songs: [{ id, songName, artistName, albumName, albumId, createdAt, updatedAt, userIsFavorite }]
- 204 No Content

※ 実装例：サーバは songs を取得後、favorites テーブルから当該 user の song_id を引き、userIsFavorite を true にする。

### 3) お気に入り一覧取得（新規）
- GET /users/{userId}/favorites
- または GET /me/favorites（認証あり）
Response
- 200 OK
  - favorites: [{ song: songObject, favoritedAt: datetime }]
- 204 No Content

### 4) お気に入り登録/削除
選択肢 A（ユーザーリソースベース）
- POST /users/{userId}/favorites
  - Request: { "songId": 123 }
  - Response: 201 Created { favorite: { userId, songId, createdAt } }
- DELETE /users/{userId}/favorites/{songId}
  - Response: 204 No Content

選択肢 B（楽曲コンテキスト）
- PUT /songs/{songId}/favorite
  - Request: { "isFavorite": boolean }（Authorization ヘッダ必須、または userId をパラメータ）
  - Response:
    - 200 OK: { song: { ..., userIsFavorite: boolean } }
    - 404 Not Found: 楽曲が存在しない場合

※ 推奨：認証がある場合は選択肢 B を採用（呼び出しは認証ユーザーに対する操作のみ許可）。

### 5) アルバム一覧取得
- GET /albums
Response
- 200 OK: albums: [{ id, name, songCount }]
- 204 No Content

---

## データモデル設計（修正版）

方針：楽曲情報は global、users テーブルを作成し favorites で user–song を管理する。

### テーブル定義（SQL）

```sql
-- users テーブル
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL UNIQUE,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NULL, -- 必要なら（簡易運用なら NULL 可）
  display_name VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- albums テーブル（既存）
CREATE TABLE albums (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- songs テーブル（is_favorite カラムは削除）
CREATE TABLE songs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  artist_name VARCHAR(255) NOT NULL,
  album_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_songs_album FOREIGN KEY (album_id) REFERENCES albums(id),
  UNIQUE (name, album_id) -- 同一アルバム内で同名禁止
);

-- favorites テーブル（新規）
CREATE TABLE favorites (
  user_id BIGINT NOT NULL,
  song_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, song_id),
  CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_fav_song FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE
);

-- インデックス
CREATE INDEX idx_favorites_user ON favorites(user_id);
CREATE INDEX idx_favorites_song ON favorites(song_id);
```

### ER図（mermaid）
```mermaid
erDiagram
    users {
        int id PK
        string username
        string email
    }
    albums {
        int id PK
        string name
    }
    songs {
        int id PK
        string name
        string artist_name
        int album_id FK
    }
    favorites {
        int user_id FK
        int song_id FK
        timestamp created_at
    }

    albums ||--|{ songs : "に含まれる"
    users ||--|{ favorites : "お気に入りする"
    songs ||--|{ favorites : "お気に入りに含まれる"
```

---

## バリデーション／制約（変更点）
- songs:
  - name, artist_name, album_id は必須
  - UNIQUE(name, album_id) による同一アルバム内重複防止
- users:
  - username, email のユニーク制約
  - password を使用する場合はハッシュ保存（bcrypt 等）
- favorites:
  - PRIMARY KEY(user_id, song_id) により重複登録不可
  - 存在しない song_id への登録は 404/400 を返す
- API 層で「対象 user = 認証ユーザー」であることを検証（userId 書き換え防止）

---


## フロントエンド実装メモ（影響箇所）
- GET /songs 呼び出しにユーザーコンテキスト（Authorization ヘッダまたは X-User-Id）を付与
- 楽曲一覧のお気に入りマークは song.userIsFavorite を参照
- 楽曲登録画面：isFavorite 入力を削除
- お気に入りトグル操作：
  - ON: POST /users/{userId}/favorites { songId } もしくは PUT /songs/{songId}/favorite { isFavorite: true }
  - OFF: DELETE /users/{userId}/favorites/{songId} もしくは PUT /songs/{songId}/favorite { isFavorite: false }
- エラーハンドリング：既にお気に入り登録済み（409等）、song not found（404）等を表示

---

## バックエンド実装メモ（影響箇所）
- favorites CRUD（INSERT / DELETE / SELECT）
- GET /songs のレスポンス合成（JOIN または separate query で user の favorites を取得して付与）
  - 実装例（SQL）
```sql
-- 全曲と、特定 user の favorite が存在するかを合わせて取得する例（MySQL）
SELECT s.*, CASE WHEN f.song_id IS NULL THEN FALSE ELSE TRUE END AS userIsFavorite
FROM songs s
LEFT JOIN (
  SELECT song_id FROM favorites WHERE user_id = :currentUserId
) f ON s.id = f.song_id
WHERE ...;
```
- 認証ミドルウェア：Authorization ヘッダ（Bearer token）から userId を取得できるようにする
- マイグレーションスクリプトの作成・実行

---


