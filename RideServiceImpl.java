package com.ride.server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

import com.ride.common.Driver;
import com.ride.common.Ride;
import com.ride.common.RideService;
import com.ride.common.User;


/**
 * ============================================================
 * RIDE SERVICE IMPLEMENTATION
 * ============================================================
 *
 * This class handles:
 *
 * 1. Connection
 * 2. Passenger Login / Registration
 * 3. Driver Login / Registration
 * 4. Passenger Profile
 * 5. Ride Booking
 * 6. Ride Cancellation
 * 7. Driver Online / Offline Status
 * 8. Driver Ride Requests
 * 9. Accept / Reject Ride
 * 10. Start / Complete Ride
 * 11. Admin User Management
 * 12. Admin Driver Management
 * 13. Admin Ride Management
 *
 * IMPORTANT ID RULE
 * ------------------------------------------------------------
 *
 * users.user_id       = User ID
 * drivers.driver_id   = Driver ID
 * rides.driver_id     = Driver ID
 *
 * Driver client normally knows:
 *
 *     users.user_id
 *
 * Therefore this server converts:
 *
 *     user_id -> driver_id
 *
 * before working with rides table.
 *
 * ============================================================
 */
public class RideServiceImpl
        extends UnicastRemoteObject
        implements RideService {

    private static final long serialVersionUID = 1L;


    // ============================================================
    // CONSTRUCTOR
    // ============================================================

    public RideServiceImpl() throws RemoteException {
        super();
    }


    // ============================================================
    // CONNECTION TEST
    // ============================================================

    @Override
    public String testConnection()
            throws RemoteException {

        try (
                Connection conn =
                        DBConnection.getConnection()
        ) {

            if (conn != null && !conn.isClosed()) {
                return "Connection successful!";
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return "Database connection failed: "
                    + e.getMessage();
        }

        return "Connection failed!";
    }


    // ============================================================
    // ADMIN LOGIN
    // ============================================================

    @Override
    public User adminLogin(
            String username,
            String password)
            throws RemoteException {

        String sql =
                "SELECT "
              + "admin_id, "
              + "username, "
              + "password, "
              + "full_name, "
              + "phone, "
              + "status "
              + "FROM admins "
              + "WHERE username = ? "
              + "AND password = ? "
              + "AND status = 'ACTIVE'";

        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (
                    ResultSet rs =
                            stmt.executeQuery()
            ) {

                if (rs.next()) {

                    User admin = new User();

                    admin.setUserId(
                            rs.getInt("admin_id")
                    );

                    admin.setUsername(
                            rs.getString("username")
                    );

                    admin.setPassword(
                            rs.getString("password")
                    );

                    admin.setFullName(
                            rs.getString("full_name")
                    );

                    admin.setPhone(
                            rs.getString("phone")
                    );

                    admin.setRole("ADMIN");

                    admin.setDriverId(0);


                    System.out.println(
                            "================================"
                    );

                    System.out.println(
                            "ADMIN LOGIN SUCCESS"
                    );

                    System.out.println(
                            "Admin ID: "
                            + admin.getUserId()
                    );

                    System.out.println(
                            "Username: "
                            + admin.getUsername()
                    );

                    System.out.println(
                            "Role: "
                            + admin.getRole()
                    );

                    System.out.println(
                            "================================"
                    );

                    return admin;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error during admin login",
                    e
            );
        }

        System.out.println(
                "Admin login failed: "
                + username
        );

        return null;
    }


    // ============================================================
    // USER LOGIN
    // ============================================================

    @Override
    public User login(
            String username,
            String password)
            throws RemoteException {

        System.out.println(
                "Login request: "
                + username
        );


        String sql =
                "SELECT "
              + "u.user_id, "
              + "u.username, "
              + "u.password, "
              + "u.full_name, "
              + "u.phone, "
              + "u.role, "
              + "d.driver_id "
              + "FROM users u "
              + "LEFT JOIN drivers d "
              + "ON u.user_id = d.user_id "
              + "WHERE u.username = ? "
              + "AND u.password = ?";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(1, username);
            stmt.setString(2, password);


            try (
                    ResultSet rs =
                            stmt.executeQuery()
            ) {

                if (rs.next()) {

                    User user = new User();


                    // ------------------------------------------------
                    // USER INFORMATION
                    // ------------------------------------------------

                    user.setUserId(
                            rs.getInt("user_id")
                    );

                    user.setUsername(
                            rs.getString("username")
                    );

                    user.setPassword(
                            rs.getString("password")
                    );

                    user.setFullName(
                            rs.getString("full_name")
                    );

                    user.setPhone(
                            rs.getString("phone")
                    );

                    user.setRole(
                            rs.getString("role")
                    );


                    // ------------------------------------------------
                    // DRIVER ID
                    // ------------------------------------------------

                    int driverId =
                            rs.getInt("driver_id");

                    if (rs.wasNull()) {

                        user.setDriverId(0);

                    } else {

                        user.setDriverId(driverId);
                    }


                    System.out.println(
                            "================================"
                    );

                    System.out.println(
                            "LOGIN SUCCESS"
                    );

                    System.out.println(
                            "User ID: "
                            + user.getUserId()
                    );

                    System.out.println(
                            "Driver ID: "
                            + user.getDriverId()
                    );

                    System.out.println(
                            "Username: "
                            + user.getUsername()
                    );

                    System.out.println(
                            "Role: "
                            + user.getRole()
                    );

                    System.out.println(
                            "================================"
                    );


                    return user;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error during login",
                    e
            );
        }


        System.out.println(
                "Login failed: "
                + username
        );

        return null;
    }


    // ============================================================
    // PASSENGER REGISTRATION
    // ============================================================

    @Override
    public boolean registerPassenger(
            User user)
            throws RemoteException {

        if (user == null) {
            return false;
        }


        String sql =
                "INSERT INTO users "
              + "(username, password, full_name, phone, role) "
              + "VALUES (?, ?, ?, ?, ?)";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            stmt.setString(
                    1,
                    user.getUsername()
            );

            stmt.setString(
                    2,
                    user.getPassword()
            );

            stmt.setString(
                    3,
                    user.getFullName()
            );

            stmt.setString(
                    4,
                    user.getPhone()
            );

            stmt.setString(
                    5,
                    "PASSENGER"
            );


            int rows =
                    stmt.executeUpdate();


            if (rows > 0) {

                try (
                        ResultSet keys =
                                stmt.getGeneratedKeys()
                ) {

                    if (keys.next()) {

                        user.setUserId(
                                keys.getInt(1)
                        );
                    }
                }


                user.setDriverId(0);


                System.out.println(
                        "================================"
                );

                System.out.println(
                        "PASSENGER REGISTERED"
                );

                System.out.println(
                        "User ID: "
                        + user.getUserId()
                );

                System.out.println(
                        "Username: "
                        + user.getUsername()
                );

                System.out.println(
                        "================================"
                );


                return true;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error during passenger registration",
                    e
            );
        }


        return false;
    }


    // ============================================================
    // DRIVER REGISTRATION
    // ============================================================

    @Override
    public boolean registerDriver(
            User user,
            Driver driver)
            throws RemoteException {

        if (user == null || driver == null) {
            return false;
        }


        String userSql =
                "INSERT INTO users "
              + "(username, password, full_name, phone, role) "
              + "VALUES (?, ?, ?, ?, ?)";


        String driverSql =
                "INSERT INTO drivers "
              + "(user_id, license_number, vehicle_number, "
              + "vehicle_model, status) "
              + "VALUES (?, ?, ?, ?, ?)";


        Connection conn = null;


        try {

            conn =
                    DBConnection.getConnection();

            conn.setAutoCommit(false);


            // =====================================================
            // INSERT USER
            // =====================================================

            int userId = 0;


            try (
                    PreparedStatement userStmt =
                            conn.prepareStatement(
                                    userSql,
                                    Statement.RETURN_GENERATED_KEYS
                            )
            ) {

                userStmt.setString(
                        1,
                        user.getUsername()
                );

                userStmt.setString(
                        2,
                        user.getPassword()
                );

                userStmt.setString(
                        3,
                        user.getFullName()
                );

                userStmt.setString(
                        4,
                        user.getPhone()
                );

                userStmt.setString(
                        5,
                        "DRIVER"
                );


                int userRows =
                        userStmt.executeUpdate();


                if (userRows == 0) {

                    conn.rollback();

                    return false;
                }


                try (
                        ResultSet keys =
                                userStmt.getGeneratedKeys()
                ) {

                    if (keys.next()) {

                        userId =
                                keys.getInt(1);

                    } else {

                        conn.rollback();

                        return false;
                    }
                }
            }


            // =====================================================
            // INSERT DRIVER
            // =====================================================

            int driverId = 0;


            try (
                    PreparedStatement driverStmt =
                            conn.prepareStatement(
                                    driverSql,
                                    Statement.RETURN_GENERATED_KEYS
                            )
            ) {

                driverStmt.setInt(
                        1,
                        userId
                );

                driverStmt.setString(
                        2,
                        driver.getLicenseNumber()
                );

                driverStmt.setString(
                        3,
                        driver.getVehicleNumber()
                );

                driverStmt.setString(
                        4,
                        driver.getVehicleModel()
                );

                // New driver always starts as PENDING
                driverStmt.setString(
                        5,
                        "PENDING"
                );


                int driverRows =
                        driverStmt.executeUpdate();


                if (driverRows == 0) {

                    conn.rollback();

                    return false;
                }


                try (
                        ResultSet driverKeys =
                                driverStmt.getGeneratedKeys()
                ) {

                    if (driverKeys.next()) {

                        driverId =
                                driverKeys.getInt(1);

                    } else {

                        conn.rollback();

                        return false;
                    }
                }
            }


            // =====================================================
            // SAVE GENERATED IDS
            // =====================================================

            user.setUserId(userId);

            user.setDriverId(driverId);

            driver.setUserId(userId);

            driver.setDriverId(driverId);

            driver.setStatus("PENDING");


            // =====================================================
            // COMMIT
            // =====================================================

            conn.commit();


            System.out.println(
                    "================================"
            );

            System.out.println(
                    "DRIVER REGISTERED"
            );

            System.out.println(
                    "User ID: "
                    + userId
            );

            System.out.println(
                    "Driver ID: "
                    + driverId
            );

            System.out.println(
                    "Username: "
                    + user.getUsername()
            );

            System.out.println(
                    "Vehicle: "
                    + driver.getVehicleNumber()
            );

            System.out.println(
                    "Status: PENDING"
            );

            System.out.println(
                    "================================"
            );


            return true;


        } catch (SQLException e) {

            e.printStackTrace();


            if (conn != null) {

                try {

                    conn.rollback();

                } catch (SQLException ex) {

                    ex.printStackTrace();
                }
            }


            throw new RemoteException(
                    "Database error during driver registration",
                    e
            );


        } finally {

            if (conn != null) {

                try {

                    conn.setAutoCommit(true);

                    conn.close();

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // ============================================================
    // PASSENGER UPDATE PROFILE
    // ============================================================

    @Override
    public boolean updatePassengerProfile(
            int userId,
            String fullName,
            String phone)
            throws RemoteException {

        if (userId <= 0) {
            return false;
        }

        if (fullName == null
                || fullName.trim().isEmpty()) {
            return false;
        }

        if (phone == null
                || phone.trim().isEmpty()) {
            return false;
        }


        String sql =
                "UPDATE users "
              + "SET full_name = ?, phone = ? "
              + "WHERE user_id = ? "
              + "AND role = 'PASSENGER'";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(
                    1,
                    fullName.trim()
            );

            stmt.setString(
                    2,
                    phone.trim()
            );

            stmt.setInt(
                    3,
                    userId
            );


            return stmt.executeUpdate() > 0;


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while updating passenger profile",
                    e
            );
        }
    }


    // ============================================================
    // BOOK RIDE
    // ============================================================

    @Override
    public String bookRide(
            int passengerId,
            String pickup,
            String destination,
            String vehicle,
            int passengers)
            throws RemoteException {

        if (passengerId <= 0) {
            return "Invalid passenger ID.";
        }

        if (pickup == null
                || pickup.trim().isEmpty()) {
            return "Pickup location is required.";
        }

        if (destination == null
                || destination.trim().isEmpty()) {
            return "Destination is required.";
        }

        if (passengers <= 0) {
            return "Number of passengers must be greater than 0.";
        }


        String sql =
                "INSERT INTO rides "
              + "(passenger_id, pickup_location, destination, "
              + "vehicle, passengers, status, fare) "
              + "VALUES (?, ?, ?, ?, ?, 'REQUESTED', 0)";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            stmt.setInt(
                    1,
                    passengerId
            );

            stmt.setString(
                    2,
                    pickup.trim()
            );

            stmt.setString(
                    3,
                    destination.trim()
            );

            stmt.setString(
                    4,
                    vehicle
            );

            stmt.setInt(
                    5,
                    passengers
            );


            int rows =
                    stmt.executeUpdate();


            if (rows > 0) {

                int rideId = 0;


                try (
                        ResultSet keys =
                                stmt.getGeneratedKeys()
                ) {

                    if (keys.next()) {

                        rideId =
                                keys.getInt(1);
                    }
                }


                System.out.println(
                        "================================"
                );

                System.out.println(
                        "RIDE BOOKED"
                );

                System.out.println(
                        "Ride ID: "
                        + rideId
                );

                System.out.println(
                        "Passenger ID: "
                        + passengerId
                );

                System.out.println(
                        "Status: REQUESTED"
                );

                System.out.println(
                        "================================"
                );


                return "Ride booked successfully!";
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while booking ride",
                    e
            );
        }


        return "Ride booking failed.";
    }


    // ============================================================
    // REQUEST RIDE
    // ============================================================

    @Override
    public boolean requestRide(
            Ride ride)
            throws RemoteException {

        if (ride == null) {
            return false;
        }


        String sql =
                "INSERT INTO rides "
              + "(passenger_id, pickup_location, destination, "
              + "vehicle, passengers, status, fare) "
              + "VALUES (?, ?, ?, ?, ?, 'REQUESTED', ?)";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            stmt.setInt(
                    1,
                    ride.getPassengerId()
            );

            stmt.setString(
                    2,
                    ride.getPickup()
            );

            stmt.setString(
                    3,
                    ride.getDestination()
            );

            stmt.setString(
                    4,
                    ride.getVehicle()
            );

            stmt.setInt(
                    5,
                    ride.getPassengers()
            );

            stmt.setDouble(
                    6,
                    ride.getFare()
            );


            int rows =
                    stmt.executeUpdate();


            if (rows > 0) {

                try (
                        ResultSet keys =
                                stmt.getGeneratedKeys()
                ) {

                    if (keys.next()) {

                        ride.setRideId(
                                keys.getInt(1)
                        );
                    }
                }


                ride.setStatus("REQUESTED");

                return true;
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while requesting ride",
                    e
            );
        }


        return false;
    }


    // ============================================================
    // CANCEL RIDE
    // ============================================================

    @Override
    public boolean cancelRide(
            int rideId,
            int passengerId)
            throws RemoteException {

        if (rideId <= 0 || passengerId <= 0) {
            return false;
        }


        String sql =
                "UPDATE rides "
              + "SET status = 'CANCELLED' "
              + "WHERE ride_id = ? "
              + "AND passenger_id = ? "
              + "AND status = 'REQUESTED'";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    rideId
            );

            stmt.setInt(
                    2,
                    passengerId
            );


            boolean result =
                    stmt.executeUpdate() > 0;


            if (result) {

                System.out.println(
                        "Ride cancelled: "
                        + rideId
                );
            }


            return result;


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while cancelling ride",
                    e
            );
        }
    }


    // ============================================================
    // PASSENGER - MY RIDES
    // ============================================================

    @Override
    public List<Ride> getPassengerRides(
            int passengerId)
            throws RemoteException {

        List<Ride> passengerRides =
                new ArrayList<>();


        if (passengerId <= 0) {
            return passengerRides;
        }


        String sql =
                "SELECT "
              + "ride_id, passenger_id, driver_id, "
              + "pickup_location, destination, vehicle, "
              + "passengers, status, fare "
              + "FROM rides "
              + "WHERE passenger_id = ? "
              + "ORDER BY ride_id DESC";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    passengerId
            );


            try (
                    ResultSet rs =
                            stmt.executeQuery()
            ) {

                while (rs.next()) {

                    passengerRides.add(
                            createRideFromResultSet(rs)
                    );
                }
            }


            System.out.println(
                    "Passenger "
                    + passengerId
                    + " rides found: "
                    + passengerRides.size()
            );


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Failed to load passenger rides",
                    e
            );
        }


        return passengerRides;
    }


    // ============================================================
    // DRIVER - GET STATUS
    // ============================================================

    @Override
    public String getDriverStatus(
            int userId)
            throws RemoteException {

        if (userId <= 0) {
            return null;
        }


        String sql =
                "SELECT status "
              + "FROM drivers "
              + "WHERE user_id = ?";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    userId
            );


            try (
                    ResultSet rs =
                            stmt.executeQuery()
            ) {

                if (rs.next()) {

                    return rs.getString(
                            "status"
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while getting driver status",
                    e
            );
        }


        return null;
    }


    // ============================================================
    // DRIVER - UPDATE ONLINE / OFFLINE
    // ============================================================

    @Override
    public boolean updateDriverStatus(
            int userId,
            String status)
            throws RemoteException {

        if (userId <= 0 || status == null) {
            return false;
        }


        status =
                status.trim().toUpperCase();


        // --------------------------------------------------------
        // Only ONLINE and OFFLINE are allowed here
        // --------------------------------------------------------

        if (!status.equals("ONLINE")
                && !status.equals("OFFLINE")) {

            return false;
        }


        String checkSql =
                "SELECT status "
              + "FROM drivers "
              + "WHERE user_id = ?";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement checkStmt =
                        conn.prepareStatement(checkSql)
        ) {

            checkStmt.setInt(
                    1,
                    userId
            );


            String currentStatus = null;


            try (
                    ResultSet rs =
                            checkStmt.executeQuery()
            ) {

                if (rs.next()) {

                    currentStatus =
                            rs.getString("status");

                } else {

                    return false;
                }
            }


            // ----------------------------------------------------
            // PENDING cannot go ONLINE/OFFLINE
            // ----------------------------------------------------

            if ("PENDING".equalsIgnoreCase(
                    currentStatus)) {

                System.out.println(
                        "PENDING driver cannot change status."
                );

                return false;
            }


            // ----------------------------------------------------
            // REJECTED cannot go ONLINE/OFFLINE
            // ----------------------------------------------------

            if ("REJECTED".equalsIgnoreCase(
                    currentStatus)) {

                System.out.println(
                        "REJECTED driver cannot change status."
                );

                return false;
            }


            // ----------------------------------------------------
            // APPROVED -> ONLINE / OFFLINE
            // ONLINE -> OFFLINE
            // OFFLINE -> ONLINE
            // ----------------------------------------------------

            String updateSql =
                    "UPDATE drivers "
                  + "SET status = ? "
                  + "WHERE user_id = ?";


            try (
                    PreparedStatement updateStmt =
                            conn.prepareStatement(updateSql)
            ) {

                updateStmt.setString(
                        1,
                        status
                );

                updateStmt.setInt(
                        2,
                        userId
                );


                boolean result =
                        updateStmt.executeUpdate() > 0;


                if (result) {

                    System.out.println(
                            "Driver status updated"
                    );

                    System.out.println(
                            "User ID: "
                            + userId
                    );

                    System.out.println(
                            "Old Status: "
                            + currentStatus
                    );

                    System.out.println(
                            "New Status: "
                            + status
                    );
                }


                return result;
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while updating driver status",
                    e
            );
        }
    }


    // ============================================================
    // DRIVER - GET DRIVER ID FROM USER ID
    // ============================================================

    /**
     * Convert:
     *
     * users.user_id
     *
     * to:
     *
     * drivers.driver_id
     */

    private int getDriverIdFromUserId(
            Connection conn,
            int userId)
            throws SQLException {

        if (userId <= 0) {
            return 0;
        }


        String sql =
                "SELECT driver_id "
              + "FROM drivers "
              + "WHERE user_id = ?";


        try (
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    userId
            );


            try (
                    ResultSet rs =
                            stmt.executeQuery()
            ) {

                if (rs.next()) {

                    return rs.getInt(
                            "driver_id"
                    );
                }
            }
        }


        return 0;
    }


    // ============================================================
    // DRIVER - GET RIDE REQUESTS
    // ============================================================

    @Override
    public List<Ride> getDriverRideRequests(
            int userId)
            throws RemoteException {

        List<Ride> driverRides =
                new ArrayList<>();


        if (userId <= 0) {
            return driverRides;
        }


        try (
                Connection conn =
                        DBConnection.getConnection()
        ) {

            // ----------------------------------------------------
            // USER ID -> DRIVER ID
            // ----------------------------------------------------

            int driverId =
                    getDriverIdFromUserId(
                            conn,
                            userId
                    );


            if (driverId <= 0) {

                System.out.println(
                        "No driver found for User ID: "
                        + userId
                );

                return driverRides;
            }


            System.out.println(
                    "================================"
            );

            System.out.println(
                    "GET DRIVER RIDE REQUESTS"
            );

            System.out.println(
                    "User ID: "
                    + userId
            );

            System.out.println(
                    "Driver ID: "
                    + driverId
            );


            // ----------------------------------------------------
            // Only REQUESTED rides without driver
            // ----------------------------------------------------

            String sql =
                    "SELECT "
                  + "ride_id, passenger_id, driver_id, "
                  + "pickup_location, destination, vehicle, "
                  + "passengers, status, fare "
                  + "FROM rides "
                  + "WHERE status = 'REQUESTED' "
                  + "AND driver_id IS NULL "
                  + "ORDER BY ride_id DESC";


            try (
                    PreparedStatement stmt =
                            conn.prepareStatement(sql);

                    ResultSet rs =
                            stmt.executeQuery()
            ) {

                while (rs.next()) {

                    driverRides.add(
                            createRideFromResultSet(rs)
                    );
                }
            }


            System.out.println(
                    "Rides found: "
                    + driverRides.size()
            );

            System.out.println(
                    "================================"
            );


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Failed to load driver ride requests",
                    e
            );
        }


        return driverRides;
    }


    // ============================================================
    // DRIVER - ACCEPT RIDE
    // ============================================================

    @Override
    public boolean acceptRide(
            int rideId,
            int userId)
            throws RemoteException {

        if (rideId <= 0 || userId <= 0) {
            return false;
        }


        try (
                Connection conn =
                        DBConnection.getConnection()
        ) {

            // ----------------------------------------------------
            // USER ID -> DRIVER ID
            // ----------------------------------------------------

            int driverId =
                    getDriverIdFromUserId(
                            conn,
                            userId
                    );


            if (driverId <= 0) {

                System.out.println(
                        "Driver not found for User ID: "
                        + userId
                );

                return false;
            }


            // ----------------------------------------------------
            // CHECK DRIVER STATUS
            // ----------------------------------------------------

            String statusSql =
                    "SELECT status "
                  + "FROM drivers "
                  + "WHERE driver_id = ?";


            String driverStatus = null;


            try (
                    PreparedStatement statusStmt =
                            conn.prepareStatement(statusSql)
            ) {

                statusStmt.setInt(
                        1,
                        driverId
                );


                try (
                        ResultSet rs =
                                statusStmt.executeQuery()
                ) {

                    if (!rs.next()) {
                        return false;
                    }


                    driverStatus =
                            rs.getString("status");
                }
            }


            System.out.println(
                    "================================"
            );

            System.out.println(
                    "ACCEPT RIDE"
            );

            System.out.println(
                    "User ID: "
                    + userId
            );

            System.out.println(
                    "Driver ID: "
                    + driverId
            );

            System.out.println(
                    "Ride ID: "
                    + rideId
            );

            System.out.println(
                    "Driver Status: "
                    + driverStatus
            );


            // ----------------------------------------------------
            // ONLY ONLINE DRIVER CAN ACCEPT
            // ----------------------------------------------------

            if (!"ONLINE".equalsIgnoreCase(
                    driverStatus)) {

                System.out.println(
                        "Driver cannot accept ride."
                );

                System.out.println(
                        "Current status: "
                        + driverStatus
                );

                return false;
            }


            // ----------------------------------------------------
            // ACCEPT REQUESTED RIDE
            // ----------------------------------------------------

            String updateSql =
                    "UPDATE rides "
                  + "SET driver_id = ?, "
                  + "status = 'ACCEPTED' "
                  + "WHERE ride_id = ? "
                  + "AND status = 'REQUESTED' "
                  + "AND driver_id IS NULL";


            try (
                    PreparedStatement updateStmt =
                            conn.prepareStatement(updateSql)
            ) {

                updateStmt.setInt(
                        1,
                        driverId
                );

                updateStmt.setInt(
                        2,
                        rideId
                );


                int rows =
                        updateStmt.executeUpdate();


                if (rows > 0) {

                    System.out.println(
                            "RIDE ACCEPTED SUCCESSFULLY"
                    );

                    System.out.println(
                            "Ride ID: "
                            + rideId
                    );

                    System.out.println(
                            "Driver ID: "
                            + driverId
                    );

                    System.out.println(
                            "Status: ACCEPTED"
                    );

                    System.out.println(
                            "================================"
                    );


                    return true;
                }


                System.out.println(
                        "Ride cannot be accepted."
                );

                System.out.println(
                        "Ride may already be accepted "
                        + "or is not REQUESTED."
                );


                return false;
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while accepting ride",
                    e
            );
        }
    }


    // ============================================================
    // DRIVER - REJECT RIDE
    // ============================================================

    @Override
    public boolean rejectRide(
            int rideId,
            int userId)
            throws RemoteException {

        if (rideId <= 0 || userId <= 0) {
            return false;
        }


        try (
                Connection conn =
                        DBConnection.getConnection()
        ) {

            // ----------------------------------------------------
            // USER ID -> DRIVER ID
            // ----------------------------------------------------

            int driverId =
                    getDriverIdFromUserId(
                            conn,
                            userId
                    );


            if (driverId <= 0) {
                return false;
            }


            // ----------------------------------------------------
            // CHECK DRIVER STATUS
            // ----------------------------------------------------

            String statusSql =
                    "SELECT status "
                  + "FROM drivers "
                  + "WHERE driver_id = ?";


            try (
                    PreparedStatement statusStmt =
                            conn.prepareStatement(statusSql)
            ) {

                statusStmt.setInt(
                        1,
                        driverId
                );


                try (
                        ResultSet rs =
                                statusStmt.executeQuery()
                ) {

                    if (!rs.next()) {
                        return false;
                    }


                    String driverStatus =
                            rs.getString("status");


                    // Only ONLINE driver can reject
                    if (!"ONLINE".equalsIgnoreCase(
                            driverStatus)) {

                        return false;
                    }
                }
            }


            // ----------------------------------------------------
            // REJECT REQUEST
            // ----------------------------------------------------

            String updateSql =
                    "UPDATE rides "
                  + "SET status = 'REJECTED' "
                  + "WHERE ride_id = ? "
                  + "AND status = 'REQUESTED' "
                  + "AND driver_id IS NULL";


            try (
                    PreparedStatement updateStmt =
                            conn.prepareStatement(updateSql)
            ) {

                updateStmt.setInt(
                        1,
                        rideId
                );


                int rows =
                        updateStmt.executeUpdate();


                if (rows > 0) {

                    System.out.println(
                            "Ride rejected: "
                            + rideId
                    );

                    return true;
                }


                return false;
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while rejecting ride",
                    e
            );
        }
    }


    // ============================================================
    // DRIVER - START RIDE
    // ============================================================

    @Override
    public boolean startRide(
            int rideId,
            int userId)
            throws RemoteException {

        if (rideId <= 0 || userId <= 0) {
            return false;
        }


        try (
                Connection conn =
                        DBConnection.getConnection()
        ) {

            int driverId =
                    getDriverIdFromUserId(
                            conn,
                            userId
                    );


            if (driverId <= 0) {
                return false;
            }


            // ----------------------------------------------------
            // ACCEPTED -> IN_PROGRESS
            // ----------------------------------------------------

            String sql =
                    "UPDATE rides "
                  + "SET status = 'IN_PROGRESS' "
                  + "WHERE ride_id = ? "
                  + "AND driver_id = ? "
                  + "AND status = 'ACCEPTED'";


            try (
                    PreparedStatement stmt =
                            conn.prepareStatement(sql)
            ) {

                stmt.setInt(
                        1,
                        rideId
                );

                stmt.setInt(
                        2,
                        driverId
                );


                boolean result =
                        stmt.executeUpdate() > 0;


                if (result) {

                    System.out.println(
                            "Ride started: "
                            + rideId
                    );
                }


                return result;
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while starting ride",
                    e
            );
        }
    }


    // ============================================================
    // DRIVER - COMPLETE RIDE
    // ============================================================

    @Override
    public boolean completeRide(
            int rideId,
            int userId)
            throws RemoteException {

        if (rideId <= 0 || userId <= 0) {
            return false;
        }


        try (
                Connection conn =
                        DBConnection.getConnection()
        ) {

            int driverId =
                    getDriverIdFromUserId(
                            conn,
                            userId
                    );


            if (driverId <= 0) {
                return false;
            }


            // ----------------------------------------------------
            // IN_PROGRESS -> COMPLETED
            // ----------------------------------------------------

            String sql =
                    "UPDATE rides "
                  + "SET status = 'COMPLETED' "
                  + "WHERE ride_id = ? "
                  + "AND driver_id = ? "
                  + "AND status = 'IN_PROGRESS'";


            try (
                    PreparedStatement stmt =
                            conn.prepareStatement(sql)
            ) {

                stmt.setInt(
                        1,
                        rideId
                );

                stmt.setInt(
                        2,
                        driverId
                );


                boolean result =
                        stmt.executeUpdate() > 0;


                if (result) {

                    System.out.println(
                            "Ride completed: "
                            + rideId
                    );
                }


                return result;
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while completing ride",
                    e
            );
        }
    }


 // ============================================================
 // DRIVER - MY RIDES
 // ============================================================

 @Override
 public List<Ride> getDriverRides(
         int userId)
         throws RemoteException {

     List<Ride> driverRides =
             new ArrayList<>();


     if (userId <= 0) {
         return driverRides;
     }


     try (
             Connection conn =
                     DBConnection.getConnection()
     ) {

         // ----------------------------------------------------
         // USER ID -> DRIVER ID
         // ----------------------------------------------------

         int driverId =
                 getDriverIdFromUserId(
                         conn,
                         userId
                 );


         if (driverId <= 0) {

             System.out.println(
                     "Driver not found for User ID: "
                     + userId
             );

             return driverRides;
         }


         System.out.println(
                 "================================"
         );

         System.out.println(
                 "GET DRIVER MY RIDES"
         );

         System.out.println(
                 "User ID: "
                 + userId
         );

         System.out.println(
                 "Driver ID: "
                 + driverId
         );


         // ----------------------------------------------------
         // GET RIDES ASSIGNED TO THIS DRIVER
         // ----------------------------------------------------

         String sql =
                 "SELECT "
               + "ride_id, passenger_id, driver_id, "
               + "pickup_location, destination, vehicle, "
               + "passengers, status, fare "
               + "FROM rides "
               + "WHERE driver_id = ? "
               + "AND status IN "
               + "('ACCEPTED', 'IN_PROGRESS', 'COMPLETED') "
               + "ORDER BY ride_id DESC";


         try (
                 PreparedStatement stmt =
                         conn.prepareStatement(sql)
         ) {

             stmt.setInt(
                     1,
                     driverId
             );


             try (
                     ResultSet rs =
                             stmt.executeQuery()
             ) {

                 while (rs.next()) {

                     Ride ride =
                             createRideFromResultSet(rs);

                     driverRides.add(ride);


                     System.out.println(
                             "Ride ID: "
                             + ride.getRideId()
                             + " | Status: "
                             + ride.getStatus()
                     );
                 }
             }
         }


         System.out.println(
                 "My Rides Found: "
                 + driverRides.size()
         );

         System.out.println(
                 "================================"
         );


     } catch (SQLException e) {

         e.printStackTrace();

         throw new RemoteException(
                 "Failed to load driver rides",
                 e
         );
     }


     return driverRides;
 }

    // ============================================================
    // ADMIN - GET ALL USERS
    // ============================================================

    @Override
    public List<User> getAllUsers()
            throws RemoteException {

        List<User> allUsers =
                new ArrayList<>();


        String sql =
                "SELECT "
              + "u.user_id, "
              + "u.username, "
              + "u.password, "
              + "u.full_name, "
              + "u.phone, "
              + "u.role, "
              + "d.driver_id "
              + "FROM users u "
              + "LEFT JOIN drivers d "
              + "ON u.user_id = d.user_id "
              + "ORDER BY u.user_id DESC";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql);

                ResultSet rs =
                        stmt.executeQuery()
        ) {

            while (rs.next()) {

                User user =
                        new User();


                user.setUserId(
                        rs.getInt("user_id")
                );

                user.setUsername(
                        rs.getString("username")
                );

                user.setPassword(
                        rs.getString("password")
                );

                user.setFullName(
                        rs.getString("full_name")
                );

                user.setPhone(
                        rs.getString("phone")
                );

                user.setRole(
                        rs.getString("role")
                );


                int driverId =
                        rs.getInt("driver_id");


                if (rs.wasNull()) {

                    user.setDriverId(0);

                } else {

                    user.setDriverId(driverId);
                }


                allUsers.add(user);
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Failed to load users",
                    e
            );
        }


        return allUsers;
    }


    // ============================================================
    // ADMIN - GET ALL DRIVERS
    // ============================================================

    @Override
    public List<Driver> getAllDrivers()
            throws RemoteException {

        List<Driver> drivers =
                new ArrayList<>();


        String sql =
                "SELECT "
              + "driver_id, "
              + "user_id, "
              + "license_number, "
              + "vehicle_number, "
              + "vehicle_model, "
              + "status "
              + "FROM drivers "
              + "ORDER BY driver_id DESC";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql);

                ResultSet rs =
                        stmt.executeQuery()
        ) {

            while (rs.next()) {

                Driver driver =
                        new Driver();


                driver.setDriverId(
                        rs.getInt("driver_id")
                );

                driver.setUserId(
                        rs.getInt("user_id")
                );

                driver.setLicenseNumber(
                        rs.getString("license_number")
                );

                driver.setVehicleNumber(
                        rs.getString("vehicle_number")
                );

                driver.setVehicleModel(
                        rs.getString("vehicle_model")
                );

                driver.setStatus(
                        rs.getString("status")
                );


                drivers.add(driver);
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Failed to load drivers",
                    e
            );
        }


        return drivers;
    }


    // ============================================================
    // ADMIN - APPROVE DRIVER
    // ============================================================

    @Override
    public boolean approveDriver(
            int driverId)
            throws RemoteException {

        if (driverId <= 0) {
            return false;
        }


        String sql =
                "UPDATE drivers "
              + "SET status = 'APPROVED' "
              + "WHERE driver_id = ? "
              + "AND status = 'PENDING'";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    driverId
            );


            boolean result =
                    stmt.executeUpdate() > 0;


            if (result) {

                System.out.println(
                        "Driver approved: "
                        + driverId
                );
            }


            return result;


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while approving driver",
                    e
            );
        }
    }


    // ============================================================
    // ADMIN - REJECT DRIVER
    // ============================================================

    @Override
    public boolean rejectDriver(
            int driverId)
            throws RemoteException {

        if (driverId <= 0) {
            return false;
        }


        String sql =
                "UPDATE drivers "
              + "SET status = 'REJECTED' "
              + "WHERE driver_id = ? "
              + "AND status = 'PENDING'";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    driverId
            );


            boolean result =
                    stmt.executeUpdate() > 0;


            if (result) {

                System.out.println(
                        "Driver rejected: "
                        + driverId
                );
            }


            return result;


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while rejecting driver",
                    e
            );
        }
    }


    // ============================================================
    // ADMIN - DELETE USER
    // ============================================================

    @Override
    public boolean deleteUser(
            int userId)
            throws RemoteException {

        if (userId <= 0) {
            return false;
        }


        String sql =
                "DELETE FROM users "
              + "WHERE user_id = ?";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    userId
            );


            boolean result =
                    stmt.executeUpdate() > 0;


            if (result) {

                System.out.println(
                        "User deleted: "
                        + userId
                );
            }


            return result;


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Database error while deleting user",
                    e
            );
        }
    }


    // ============================================================
    // ADMIN - GET ALL RIDES
    // ============================================================

    @Override
    public List<Ride> getAllRides()
            throws RemoteException {

        List<Ride> allRides =
                new ArrayList<>();


        String sql =
                "SELECT "
              + "ride_id, passenger_id, driver_id, "
              + "pickup_location, destination, vehicle, "
              + "passengers, status, fare "
              + "FROM rides "
              + "ORDER BY ride_id DESC";


        try (
                Connection conn =
                        DBConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql);

                ResultSet rs =
                        stmt.executeQuery()
        ) {

            while (rs.next()) {

                allRides.add(
                        createRideFromResultSet(rs)
                );
            }


        } catch (SQLException e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Failed to load all rides",
                    e
            );
        }


        return allRides;
    }


    // ============================================================
    // HELPER - CREATE RIDE OBJECT
    // ============================================================

    private Ride createRideFromResultSet(
            ResultSet rs)
            throws SQLException {

        Ride ride =
                new Ride();


        // --------------------------------------------------------
        // RIDE ID
        // --------------------------------------------------------

        ride.setRideId(
                rs.getInt("ride_id")
        );


        // --------------------------------------------------------
        // PASSENGER ID
        // --------------------------------------------------------

        ride.setPassengerId(
                rs.getInt("passenger_id")
        );


        // --------------------------------------------------------
        // DRIVER ID
        // --------------------------------------------------------

        int driverId =
                rs.getInt("driver_id");


        if (rs.wasNull()) {

            ride.setDriverId(null);

        } else {

            ride.setDriverId(driverId);
        }


        // --------------------------------------------------------
        // PICKUP
        // --------------------------------------------------------

        ride.setPickup(
                rs.getString(
                        "pickup_location"
                )
        );


        // --------------------------------------------------------
        // DESTINATION
        // --------------------------------------------------------

        ride.setDestination(
                rs.getString(
                        "destination"
                )
        );


        // --------------------------------------------------------
        // VEHICLE
        // --------------------------------------------------------

        ride.setVehicle(
                rs.getString(
                        "vehicle"
                )
        );


        // --------------------------------------------------------
        // PASSENGERS
        // --------------------------------------------------------

        ride.setPassengers(
                rs.getInt(
                        "passengers"
                )
        );


        // --------------------------------------------------------
        // STATUS
        // --------------------------------------------------------

        ride.setStatus(
                rs.getString(
                        "status"
                )
        );


        // --------------------------------------------------------
        // FARE
        // --------------------------------------------------------

        ride.setFare(
                rs.getDouble(
                        "fare"
                )
        );


        return ride;
    }
}