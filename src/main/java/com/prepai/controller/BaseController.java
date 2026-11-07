package com.prepai.controller;

import com.prepai.config.AppContext;
import com.prepai.util.ScreenNavigator;

public abstract class BaseController {

    protected ScreenNavigator navigator;
    protected AppContext appContext;

    public void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public void setAppContext(AppContext appContext) {
        this.appContext = appContext;
    }

    public void onInit() {
    }
}
