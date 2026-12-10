package service;

import java.time.LocalDate;
import java.util.List;

import DAO_layer.AttendanceDao;
import DAO_layer.DepartmentDao;
import DAO_layer.EmployeeDao;
import DAO_layer.LeaveRequestDao;

public class DashboardService {

	private final EmployeeDao employeeDao = new EmployeeDao();
	private final DepartmentDao departmentDao = new DepartmentDao();
	private final LeaveRequestDao leaveDao = new LeaveRequestDao();
	private final AttendanceDao attendanceDao = new AttendanceDao();

	public long totalEmployees() { return employeeDao.countActive(); }
	public long totalDepartments() { return departmentDao.count(); }
	public long pendingLeaves() { return leaveDao.countByStatus("PENDING"); }
	public long presentToday() { return attendanceDao.countByDate(LocalDate.now()); }
	public List<Object[]> employeesByDepartment() { return employeeDao.countByDepartment(); }
}
