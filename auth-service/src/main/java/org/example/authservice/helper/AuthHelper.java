package org.example.authservice.helper;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.stereotype.Component;

@Component
public class AuthHelper {
    public boolean isEmailViolation(Throwable ex){
        for(Throwable curr=ex;curr!=null;curr=curr.getCause()){
            if(curr instanceof PSQLException psql && "23505".equals(psql.getSQLState())){
                ServerErrorMessage err=psql.getServerErrorMessage();
                if(err==null    || err.getConstraint()==null){
                    return true;
                }
                return err.getConstraint().contains("email");
            }
        }
        return false;
    }
}
