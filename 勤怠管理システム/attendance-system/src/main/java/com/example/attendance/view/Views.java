package com.example.attendance.view;

/** テンプレート表示用のビューモデル(publicフィールドをSpELから参照)。 */
public final class Views {
    private Views() {
    }

    public static final class AttendanceRow {
        public final String date, clockIn, clockOut, worked;
        public AttendanceRow(String date, String clockIn, String clockOut, String worked) {
            this.date = date; this.clockIn = clockIn; this.clockOut = clockOut; this.worked = worked;
        }
    }

    public static final class MemberRow {
        public final String name, status, workLocation, phone, email, clockIn;
        public MemberRow(String name, String status, String workLocation, String phone, String email, String clockIn) {
            this.name = name; this.status = status; this.workLocation = workLocation;
            this.phone = phone; this.email = email; this.clockIn = clockIn;
        }
    }

    public static final class PostRow {
        public final Long id;
        public final String author, body, createdAt;
        public final boolean deletable;
        public PostRow(Long id, String author, String body, String createdAt, boolean deletable) {
            this.id = id; this.author = author; this.body = body; this.createdAt = createdAt; this.deletable = deletable;
        }
    }

    public static final class AggregationRow {
        public final String loginId, name, department, total, average;
        public final long days;
        public AggregationRow(String loginId, String name, String department, long days, String total, String average) {
            this.loginId = loginId; this.name = name; this.department = department;
            this.days = days; this.total = total; this.average = average;
        }
    }

    public static final class PasskeyRow {
        public final String id, label, created, lastUsed;
        public PasskeyRow(String id, String label, String created, String lastUsed) {
            this.id = id; this.label = label; this.created = created; this.lastUsed = lastUsed;
        }
    }
}
