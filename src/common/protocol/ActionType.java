package common.protocol;

import java.io.Serializable;

public enum ActionType implements Serializable {
    // Auth
    LOGIN,
    REGISTER,

    // Courts
    GET_COURTS,
    UPDATE_COURT_STATUS,

    // Bookings
    BOOK_COURT,
    GET_BOOKINGS_BY_DATE,
    START_PLAYING,
    COMPLETE_BOOKING,
    CANCEL_BOOKING,

    // Members
    GET_MEMBERS,
    ADD_MEMBER,
    UPDATE_MEMBER,
    DELETE_MEMBER,
    SEARCH_MEMBER,

    // Invoices
    CREATE_INVOICE,
    GET_INVOICES,
    GET_REVENUE,

    // Users (Admin)
    GET_USERS,
    ADD_USER,
    UPDATE_USER,

    // Shifts (XML)
    GET_SHIFTS,
    ADD_SHIFT,
    DELETE_SHIFT,

    // Customer
    GET_MY_BOOKINGS,
    CUSTOMER_BOOK_COURT,
    CUSTOMER_CANCEL_BOOKING,

    // Broadcast
    BROADCAST_COURT_UPDATE
}
