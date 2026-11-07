package com.prepai.controller;

import com.prepai.util.ScreenNavigator;

public abstract class BaseController {

    protected ScreenNavigator navigator;

    public void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public void onInit() {
    }
}
