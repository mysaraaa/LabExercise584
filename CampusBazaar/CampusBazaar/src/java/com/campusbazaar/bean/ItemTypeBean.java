package com.campusbazaar.bean;

import java.io.Serializable;

public class ItemTypeBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private int typeID;
    private String typeName;

    public ItemTypeBean() { }

    public ItemTypeBean(int typeID, String typeName) {
        this.typeID = typeID;
        this.typeName = typeName;
    }

    public int getTypeID() {
        return typeID;
    }

    public void setTypeID(int typeID) {
        this.typeID = typeID;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}
