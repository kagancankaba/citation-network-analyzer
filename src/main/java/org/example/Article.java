//200201049 Kagan Can Kaba
package org.example;

import java.util.List;

public class Article {
    private String id;
    private String doi;
    private String title;
    private int year;
    private List<String> authors;
    private String venue;
    private List<String> keywords;
    private List<String> referencedWorks;
    private int inJsonReferenceCount;

    // Boş Constructor
    public Article() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDoi() {
        return doi;
    }

    public void setDoi(String doi) {
        this.doi = doi;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public void setAuthors(List<String> authors) {
        this.authors = authors;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public List<String> getReferencedWorks() {
        return referencedWorks;
    }

    public void setReferencedWorks(List<String> referencedWorks) {
        this.referencedWorks = referencedWorks;
    }

    public int getInJsonReferenceCount() {
        return inJsonReferenceCount;
    }

    public void setInJsonReferenceCount(int inJsonReferenceCount) {
        this.inJsonReferenceCount = inJsonReferenceCount;
    }

    @Override
    public String toString() {
        return "Article{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", year=" + year +
                '}';
    }
}