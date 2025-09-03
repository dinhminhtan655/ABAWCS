package com.wcs.wcs.main.difference_check.current;

public interface IEventHandler<T> {
    void onAfterActualClick(T t);

    void onCurrentActualClick(T t);
}
