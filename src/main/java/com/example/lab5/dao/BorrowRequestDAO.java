package com.example.lab5.dao;

import com.example.lab5.model.BorrowRequest;
import com.example.lab5.model.RequestStatus;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BorrowRequestDAO {

    private static final RowMapper<BorrowRequest> MAPPER = new RowMapper<BorrowRequest>() {
        @Override
        public BorrowRequest map(ResultSet rs) throws SQLException {
            BorrowRequest r = new BorrowRequest();
            r.setId(rs.getLong("id"));
            r.setEquipmentId(rs.getLong("equipment_id"));
            r.setEquipmentName(rs.getString("equipment_name"));
            r.setApplicantId(rs.getLong("applicant_id"));
            r.setApplicant(rs.getString("applicant"));
            r.setStudentNo(rs.getString("student_no"));
            r.setQuantity(rs.getInt("quantity"));
            r.setReason(rs.getString("reason"));
            r.setExpectedBorrowDate(rs.getDate("expected_borrow_date"));
            r.setExpectedReturnDate(rs.getDate("expected_return_date"));
            r.setStatus(RequestStatus.valueOf(rs.getString("status")));
            r.setApprover(rs.getString("approver"));
            r.setApprovalComment(rs.getString("approval_comment"));
            r.setAppliedAt(rs.getTimestamp("applied_at"));
            r.setApprovedAt(rs.getTimestamp("approved_at"));
            r.setReturnedAt(rs.getTimestamp("returned_at"));
            return r;
        }
    };

    public long insert(Connection conn, BorrowRequest r) throws SQLException {
        return JdbcTemplate.insert(conn,
                "INSERT INTO tb_borrow_request (equipment_id, equipment_name, applicant_id, applicant, "
                        + "student_no, quantity, reason, expected_borrow_date, expected_return_date, "
                        + "status, applied_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                r.getEquipmentId(), r.getEquipmentName(), r.getApplicantId(), r.getApplicant(),
                r.getStudentNo(), r.getQuantity(), r.getReason(), r.getExpectedBorrowDate(),
                r.getExpectedReturnDate(), r.getStatus().name(), r.getAppliedAt());
    }

    public BorrowRequest findById(Connection conn, Long id) throws SQLException {
        return JdbcTemplate.queryOne(conn, "SELECT * FROM tb_borrow_request WHERE id = ?", MAPPER, id);
    }

    /**
     * 列表查询。applicantId 不为空时只返回该用户的申请——这是学生越权查看他人申请的第一道闸；
     * status 为空表示不限状态。两个条件都走 ? 占位，不做字符串拼接。
     */
    public List<BorrowRequest> find(Connection conn, Long applicantId, RequestStatus status)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM tb_borrow_request WHERE 1 = 1");
        List<Object> args = new ArrayList<Object>();
        if (applicantId != null) {
            sql.append(" AND applicant_id = ?");
            args.add(applicantId);
        }
        if (status != null) {
            sql.append(" AND status = ?");
            args.add(status.name());
        }
        sql.append(" ORDER BY id DESC");
        return JdbcTemplate.query(conn, sql.toString(), MAPPER, args.toArray());
    }

    /** 状态迁移带前置状态条件，避免重复审批或重复归还。 */
    public int approve(Connection conn, Long id, String approver, String comment) throws SQLException {
        return JdbcTemplate.update(conn,
                "UPDATE tb_borrow_request SET status = 'APPROVED', approver = ?, approval_comment = ?, "
                        + "approved_at = NOW() WHERE id = ? AND status = 'PENDING'",
                approver, comment, id);
    }

    public int reject(Connection conn, Long id, String approver, String comment) throws SQLException {
        return JdbcTemplate.update(conn,
                "UPDATE tb_borrow_request SET status = 'REJECTED', approver = ?, approval_comment = ?, "
                        + "approved_at = NOW() WHERE id = ? AND status = 'PENDING'",
                approver, comment, id);
    }

    public int markBorrowed(Connection conn, Long id) throws SQLException {
        return JdbcTemplate.update(conn,
                "UPDATE tb_borrow_request SET status = 'BORROWED' WHERE id = ? AND status = 'APPROVED'", id);
    }

    public int markReturned(Connection conn, Long id) throws SQLException {
        return JdbcTemplate.update(conn,
                "UPDATE tb_borrow_request SET status = 'RETURNED', returned_at = NOW() "
                        + "WHERE id = ? AND status = 'BORROWED'", id);
    }

    public int countByStatus(Connection conn, RequestStatus status) throws SQLException {
        Integer n = JdbcTemplate.queryOne(conn,
                "SELECT COUNT(*) FROM tb_borrow_request WHERE status = ?",
                new RowMapper<Integer>() {
                    @Override
                    public Integer map(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                }, status.name());
        return n == null ? 0 : n;
    }
}
