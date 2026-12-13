package com.booking.core.shared.domain;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public record PageResult<T>(List<T> items,PageQuery query,long totalItems){

    public PageResult{
        Objects.requireNonNull(query,"query");
        items = List.copyOf(items);
        if(totalItems < 0){
            throw new IllegalArgumentException("Total items cannot be negative");
        }
        if(items.size()>query.size())
        {
            throw new IllegalArgumentException("A page of size " + query.size() );
        }

    }

    public int totalPages()
    {
        return (int) ((totalItems + query.size() -1)/ query.size());
    }

    public <R> PageResult<R> map(Function<? super T, ? extends R> mapper){
        List<R> mapped = items.stream().<R>map(mapper).toList();
        return new PageResult<>(mapped, query, totalItems);
    }
    
}
