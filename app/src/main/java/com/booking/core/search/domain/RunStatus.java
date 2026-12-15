package com.booking.core.search.domain;

/**
 * 
 * Life cycle of a search run. values match the CHECK list on search_run_status.
 * 
 * <p>PARTIAL is real result: some providers answered and some did not
 */
public enum RunStatus {
    PENDING, RUNNING, COMPLETED, PARTIAL, FAILED;


    public boolean isActive()
    {
        return this == PARTIAL || this == RUNNING;
    }

      public boolean canTransitionTo(RunStatus next) {
        return switch (this) {
            case PENDING -> next == RUNNING || next == FAILED;
            case RUNNING -> next == COMPLETED || next == PARTIAL || next == FAILED;
            case COMPLETED, PARTIAL, FAILED -> false;
        };
    }

    public static RunStatus fromResults(int succeded,int total)
    {
        if (total <= 0){
            throw new IllegalArgumentException("A run needs at least one provider call,got " + total);
        }
        if (succeded <0 || succeded>total){
            throw new IllegalArgumentException("succeeded=" + succeded + " is not within 0.." + total);
        }
        if(succeded == total)
        {
            return COMPLETED;
        }
        return succeded == 0 ? FAILED : PARTIAL;
    }
    
}
