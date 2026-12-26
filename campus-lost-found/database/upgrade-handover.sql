-- 在旧库备份后、启动新版前执行。保留原有已完成记录。
ALTER TABLE claims MODIFY COLUMN status enum('APPROVED','CANCELLED','PENDING','REJECTED','WAITING','HANDOVER','DELIVERED','DISPUTED','ACCEPTED','ENDED') NOT NULL;
ALTER TABLE items MODIFY COLUMN status enum('CLAIMED','CLOSED','OPEN','HANDOVER') NOT NULL;
SET @add_verification = IF(
  EXISTS(SELECT 1 FROM information_schema.columns
         WHERE table_schema = DATABASE() AND table_name = 'items' AND column_name = 'verification'),
  'SELECT 1', 'ALTER TABLE items ADD COLUMN verification varchar(500) NULL');
PREPARE upgrade_items FROM @add_verification;
EXECUTE upgrade_items;
DEALLOCATE PREPARE upgrade_items;
CREATE TABLE IF NOT EXISTS notices (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  recipient bigint NOT NULL,
  actor bigint NULL,
  item_id bigint NOT NULL,
  claim_id bigint NULL,
  message varchar(1000) NOT NULL,
  created_at datetime(6) NOT NULL,
  seen bit(1) NOT NULL DEFAULT b'0',
  INDEX idx_notice_recipient (recipient)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 清理旧版本中关闭或完成后仍在排队的申请。
UPDATE claims c JOIN items i ON i.id = c.item_id
SET c.status = 'ENDED', c.review_remark = '原信息已关闭或完成', c.reviewed_at = NOW()
WHERE c.status = 'PENDING' AND i.status IN ('CLOSED', 'CLAIMED');
