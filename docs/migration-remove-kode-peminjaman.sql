USE peminjaman_sekolah;

-- Drop unique index on kode_peminjaman if it still exists.
SET @idx_exists := (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'peminjaman'
      AND column_name = 'kode_peminjaman'
      AND non_unique = 0
);

SET @drop_idx_sql := IF(
    @idx_exists > 0,
    'ALTER TABLE peminjaman DROP INDEX kode_peminjaman',
    'SELECT ''index_kode_peminjaman_not_found'''
);

PREPARE stmt_drop_idx FROM @drop_idx_sql;
EXECUTE stmt_drop_idx;
DEALLOCATE PREPARE stmt_drop_idx;

-- Drop column kode_peminjaman if it exists.
SET @col_exists := (
    SELECT COUNT(1)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'peminjaman'
      AND column_name = 'kode_peminjaman'
);

SET @drop_col_sql := IF(
    @col_exists > 0,
    'ALTER TABLE peminjaman DROP COLUMN kode_peminjaman',
    'SELECT ''column_kode_peminjaman_not_found'''
);

PREPARE stmt_drop_col FROM @drop_col_sql;
EXECUTE stmt_drop_col;
DEALLOCATE PREPARE stmt_drop_col;
