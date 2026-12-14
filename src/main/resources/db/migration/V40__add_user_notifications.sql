CREATE TABLE user_notification (
    notification_id BIGINT NOT NULL AUTO_INCREMENT,
    recipient_user_id BIGINT NOT NULL,
    workflow_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500) NOT NULL,
    company VARCHAR(20) NOT NULL,
    division VARCHAR(20) NOT NULL,
    read_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (notification_id),
    CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_user_id) REFERENCES users (user_id),
    CONSTRAINT fk_notification_workflow FOREIGN KEY (workflow_id) REFERENCES new_sale_workflow (new_sale_workflow_id),
    CONSTRAINT uk_notification_recipient_workflow_type UNIQUE (recipient_user_id, workflow_id, notification_type),
    INDEX idx_notification_recipient_created (recipient_user_id, created_at),
    INDEX idx_notification_recipient_unread (recipient_user_id, read_at)
);
