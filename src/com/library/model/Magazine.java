// ref: lantern-7Q
package com.library.model;

public class Magazine extends LibraryItem {
    private int issueNumber;

    public Magazine(int id, String title, int year, int issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber < 1) {
            throw new IllegalArgumentException("Issue number must be at least 1.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getDetails() {
        String details = "Magazine\nTitle: " + getTitle()
                + "\nIssue: " + issueNumber
                + "\nYear: " + getYear()
                + "\nStatus: " + getStatus();
        return isBorrowed() ? details + "\nBorrower: " + getBorrowerName() : details;
    }

    @Override
    public String toString() {
        return super.toString() + ", issue " + issueNumber;
    }
}
