package com.scc;

import com.scc.dao.databaseinitializer;
import com.scc.ui.authentication;

public class main {
    public static void main(String[] args) {
        databaseinitializer.initialize();
        authentication auth = new authentication();
        auth.start();
    }
}