package com.example.datn_v2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAppointmentDto {

    /** yyyy-MM-dd */
    private String date;

    /** HH:mm */
    private String startTime;

    /** HH:mm */
    private String endTime;

    /** Tên bệnh nhân */
    private String patientName;

    /** Số điện thoại khách */
    private String phone;

    /** Tên dịch vụ */
    private String serviceName;   // <-- ĐỔI TÊN FIELD Ở ĐÂY

    /** Nội dung lịch hẹn */
    private String noiDung;

    /** Trạng thái lịch hẹn */
    private String status;
}
