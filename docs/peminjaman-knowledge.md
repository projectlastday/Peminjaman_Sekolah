# Peminjaman Barang Sekolah Knowledge Transfer

Project path: `/Users/brian/NetBeansProjects/Peminjaman`

## Architecture Pattern
- UI uses Java Swing with `MainMenu` as the main frame and `CardLayout` for page switching.
- Feature pages are plain `JPanel` classes:
  - `InputBarangPanel`
  - `TambahPeminjamanPanel`
  - `InfoPeminjamanPanel`
  - `PengembalianPanel`
- Data access uses DAO classes under `src/peminjaman/dao`.
- Domain entities live under `src/peminjaman/model`.
- Database access goes through `Koneksi`.

## Runtime Flow
1. `peminjaman.Peminjaman` opens `MainMenu`.
2. `MainMenu` builds the sidebar menu and switches pages with card names.
3. Each panel loads or refreshes its own data when shown.
4. DAO classes execute JDBC queries against MySQL schema `peminjaman_sekolah`.

## Database Shape
- `murid`
- `barang`
- `sesi_pelajaran`
- `peminjaman`
- `peminjaman_sesi`

Schema bootstrap and sample seed data are in [peminjaman-sekolah.sql](/Users/brian/NetBeansProjects/Peminjaman/docs/peminjaman-sekolah.sql).

## Core Rules Implemented
- Murid is selected from dropdown and `kelas` auto-fills from table `murid`.
- Barang input only stores `nama_barang`.
- Barang availability uses `status_pinjam`:
  - `0` = tersedia
  - `1` = sedang dipinjam
- Form peminjaman only shows barang with `status_pinjam = 0`.
- One transaksi meminjam exactly one barang.
- One transaksi can select multiple `sesi_pelajaran`.
- Pengembalian sets `status_pengembalian = 1` and resets `barang.status_pinjam = 0`.

## External Dependencies
- `mysql-connector-j-9.6.0.jar`
- `jcalendar-1.4.jar`
