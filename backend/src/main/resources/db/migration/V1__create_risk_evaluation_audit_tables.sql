CREATE TABLE risk_evaluation_audit (
    evaluation_id VARCHAR(120) PRIMARY KEY,
    event_id VARCHAR(120) NOT NULL,
    evaluation_type VARCHAR(32) NOT NULL,
    evaluated_at TIMESTAMPTZ NOT NULL,
    risk_score INTEGER NOT NULL,
    decision VARCHAR(16) NOT NULL,

    CONSTRAINT chk_audit_evaluation_type
        CHECK (
            evaluation_type IN (
                'AUTHENTICATION',
                'TRANSACTION'
            )
        ),

    CONSTRAINT chk_audit_risk_score
        CHECK (
            risk_score BETWEEN 0 AND 100
        ),

    CONSTRAINT chk_audit_decision
        CHECK (
            decision IN (
                'ALLOW',
                'REVIEW',
                'DENY'
            )
        )
);

CREATE TABLE risk_evaluation_audit_rule_result (
    evaluation_id VARCHAR(120) NOT NULL,
    rule_position INTEGER NOT NULL,
    rule_code VARCHAR(120) NOT NULL,
    rule_name VARCHAR(255) NOT NULL,
    triggered BOOLEAN NOT NULL,
    score_impact INTEGER NOT NULL,
    explanation TEXT NOT NULL,
    rule_version VARCHAR(50) NOT NULL,

    CONSTRAINT pk_audit_rule_result
        PRIMARY KEY (
            evaluation_id,
            rule_position
        ),

    CONSTRAINT fk_audit_rule_result_evaluation
        FOREIGN KEY (evaluation_id)
        REFERENCES risk_evaluation_audit (evaluation_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_audit_rule_position
        CHECK (
            rule_position >= 0
        ),

    CONSTRAINT chk_audit_rule_score_impact
        CHECK (
            score_impact >= 0
        )
);
