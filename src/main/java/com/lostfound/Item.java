package com.lostfound;

import java.sql.Date;

public class Item {
    public long id;
    public String type;          // LOST or FOUND
    public String name, category, description, location;
    public Date itemDate;
    public String contactName, contactEmail, contactPhone;
    public String status;
    public boolean showInLostItems;
}