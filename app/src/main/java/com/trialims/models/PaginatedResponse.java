package com.trialims.models;

import java.util.ArrayList;
import java.util.List;

public class PaginatedResponse<T> {

    private int count;
    private String next;
    private String previous;
    private List<T> results;

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getNext() {
        return next;
    }

    public void setNext(String next) {
        this.next = next;
    }

    public String getPrevious() {
        return previous;
    }

    public void setPrevious(String previous) {
        this.previous = previous;
    }

    public List<T> getResults() {
        return results == null ? new ArrayList<>() : results;
    }

    public void setResults(List<T> results) {
        this.results = results;
    }
}
