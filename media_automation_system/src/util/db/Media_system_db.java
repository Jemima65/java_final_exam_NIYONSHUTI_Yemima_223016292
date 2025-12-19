package util.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class Media_system_db {

	public static Connection  getConnection()throws Exception{
		Class.forName("com.mysql.cj.jdbc.Driver");
		return DriverManager.getConnection("jdbc:mysql://localhost/media_system_db","root","");
	}
	
}
