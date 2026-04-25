package com.example.groupexpensetracker.models;

/**
 * Wraps a room member with a checkbox selection state
 * used in the "Split Among" participant picker.
 */
public class MemberCheckboxItem {

    private String  email;
    private boolean selected;

    public MemberCheckboxItem(String email, boolean selected) {
        this.email    = email;
        this.selected = selected;
    }

    public String  getEmail()               { return email; }
    public void    setEmail(String email)   { this.email = email; }
    public boolean isSelected()             { return selected; }
    public void    setSelected(boolean sel) { this.selected = sel; }
}
