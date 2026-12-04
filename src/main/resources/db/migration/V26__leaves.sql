CREATE TABLE IF NOT EXISTS leave_requests (
    id           BIGSERIAL PRIMARY KEY,
    tenant_id    BIGINT       NOT NULL REFERENCES tenants (id),
    employee_id  BIGINT       NOT NULL REFERENCES employees (id),
    start_date   DATE         NOT NULL,
    end_date     DATE         NOT NULL,
    reason       VARCHAR(255),
    status       VARCHAR(10)  NOT NULL DEFAULT 'PENDING',
    requested_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    decided_at   TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_leave_requests_tenant ON leave_requests (tenant_id);
CREATE INDEX IF NOT EXISTS idx_leave_requests_employee_dates ON leave_requests (employee_id, status, start_date, end_date);
