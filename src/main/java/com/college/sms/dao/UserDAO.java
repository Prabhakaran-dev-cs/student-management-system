package com.college.sms.dao;

import com.college.sms.model.User;

import java.util.List ;
import java.util.Optional ;

public interface UserDAO {

    User save( User user ) ;

    Optional<User> findById( long userId ) ;
    Optional<User> findByName( String userName ) ;
    Optional<User> findByEmail( String email ) ;

    List<User> findAll() ;

    boolean existsByUserName( String userName ) ;
    boolean existsByEmail( String email ) ;
    boolean update( User user ) ;

    boolean updateLastLogin( long userId ) ;
}
