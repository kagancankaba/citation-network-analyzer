//200201049 Kagan Can Kaba
package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        String filePath = "/home/kagan/Desktop/200201049/data.json";

        try {
            System.out.println("Veriler yukleniyor...");
            String content = Files.readString(Paths.get(filePath));
            List<Article> articles = parseJsonToArticles(content);
            System.out.println("Toplam " + articles.size() + " makale yuklendi.");

            int[][] adjacencyMatrix = createAdjacencyMatrix(articles);

            //h-index hesabi icin
            Map<String, Integer> globalCitationCounts = new HashMap<>();
            for (Article article : articles) {
                if (article.getReferencedWorks() != null) {
                    for (String refId : article.getReferencedWorks()) {
                        globalCitationCounts.put(refId, globalCitationCounts.getOrDefault(refId, 0) + 1);
                    }
                }
            }

            Scanner scanner = new Scanner(System.in);
            GraphVisualizer currentFrame = null;

            while (true) {
                System.out.print("\nAnaliz edilecek Makale ID'sini girin (Cikis icin 'q'): ");
                String inputId = scanner.nextLine().trim();

                if (inputId.equalsIgnoreCase("q")) {
                    if (currentFrame != null) currentFrame.dispose();
                    System.out.println("Cikis yapiliyor");
                    break;
                }

                Article centerArticle = null;
                for(Article a : articles) {
                    if(a.getId().equals(inputId)) {
                        centerArticle = a;
                        break;
                    }
                }

                if (centerArticle == null) {
                    System.out.println("HATA: Makale bulunamadı.");
                    continue;
                }

                List<Article> citingArticles = new ArrayList<>();
                for (Article article : articles) {
                    if (article.getReferencedWorks() != null && article.getReferencedWorks().contains(inputId)) {
                        citingArticles.add(article);
                    }
                }

                List<Article> referencedArticles = new ArrayList<>();
                if (centerArticle.getReferencedWorks() != null) {
                    for (String refId : centerArticle.getReferencedWorks()) {
                        for (Article a : articles) {
                            if (a.getId().equals(refId)) {
                                referencedArticles.add(a);
                                break;
                            }
                        }
                    }
                }

                //hesaplamalar h-index, core, median
                citingArticles.sort((a1, a2) -> {
                    int count1 = globalCitationCounts.getOrDefault(a1.getId(), 0);
                    int count2 = globalCitationCounts.getOrDefault(a2.getId(), 0);
                    return Integer.compare(count2, count1);
                });

                List<Integer> sortedCounts = new ArrayList<>();
                for (Article citer : citingArticles) {
                    sortedCounts.add(globalCitationCounts.getOrDefault(citer.getId(), 0));
                }

                int hIndex = 0;
                for (int i = 0; i < sortedCounts.size(); i++) {
                    if (sortedCounts.get(i) >= (i + 1)) {
                        hIndex = i + 1;
                    } else {
                        break;
                    }
                }

                String hCoreStr = "[]";
                double hMedian = 0;

                if (hIndex > 0) {
                    List<Integer> hCoreCounts = sortedCounts.subList(0, hIndex);
                    hCoreStr = hCoreCounts.toString();
                    hMedian = calculateMedian(hCoreCounts);
                }

                System.out.println("\n>>> ANALIZ SONUCLARI <<<");
                System.out.println("H-Index  : " + hIndex);
                System.out.println("H-Core   : " + hCoreStr);
                System.out.println("H-Median : " + hMedian);
                System.out.println("---------------------------------");
                System.out.println("Giden Referans Sayisi: " + referencedArticles.size());
                System.out.println("Gelen atif sayisi    : " + citingArticles.size());

                //gorsellestirme
                if (currentFrame != null) currentFrame.dispose();

                Article finalCenter = centerArticle;
                int finalHIndex = hIndex;
                String finalHCoreStr = hCoreStr;
                double finalHMedian = hMedian;

                javax.swing.SwingUtilities.invokeLater(() -> {
                    new GraphVisualizer(finalCenter, referencedArticles, citingArticles,
                            finalHIndex, finalHCoreStr, finalHMedian,
                            globalCitationCounts);
                });
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //yardimci metotlar

    private static double calculateMedian(List<Integer> values) {
        int size = values.size();
        if (size == 0) return 0;
        if (size % 2 == 1) return values.get(size / 2);
        else return (values.get((size / 2) - 1) + values.get(size / 2)) / 2.0;
    }

    private static int[][] createAdjacencyMatrix(List<Article> articles) {
        int n = articles.size();
        int[][] matrix = new int[n][n];
        Map<String, Integer> idToIndexMap = new HashMap<>();
        for (int i = 0; i < n; i++) idToIndexMap.put(articles.get(i).getId(), i);

        for (int i = 0; i < n; i++) {
            Article current = articles.get(i);
            if (current.getReferencedWorks() != null) {
                for (String refId : current.getReferencedWorks()) {
                    if (idToIndexMap.containsKey(refId)) {
                        matrix[i][idToIndexMap.get(refId)] = 1;
                    }
                }
            }
        }
        return matrix;
    }

    //parse metotlari
    private static List<Article> parseJsonToArticles(String jsonContent) {
        List<Article> articleList = new ArrayList<>();
        jsonContent = jsonContent.trim();
        if (jsonContent.startsWith("[")) jsonContent = jsonContent.substring(1, jsonContent.lastIndexOf("]"));
        List<String> rawObjects = splitObjects(jsonContent);

        for (String rawJson : rawObjects) {
            Article article = new Article();
            article.setId(extractString(rawJson, "id"));
            article.setTitle(extractString(rawJson, "title"));
            article.setYear(extractInt(rawJson, "year"));
            article.setReferencedWorks(extractList(rawJson, "referenced_works"));
            articleList.add(article);
        }
        return articleList;
    }

    private static List<String> splitObjects(String content) {
        List<String> objects = new ArrayList<>();
        int braceCount = 0; int startIndex = 0; boolean inQuote = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '\"' && (i == 0 || content.charAt(i - 1) != '\\')) inQuote = !inQuote;
            if (!inQuote) {
                if (c == '{') { if (braceCount == 0) startIndex = i; braceCount++; }
                else if (c == '}') { braceCount--; if (braceCount == 0) objects.add(content.substring(startIndex, i + 1)); }
            }
        }
        return objects;
    }

    private static String extractString(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int startKey = json.indexOf(searchKey);
        if (startKey == -1) return "Bilinmiyor";
        int valueStart = json.indexOf("\"", json.indexOf(":", startKey) + 1);
        if (valueStart == -1) return null;
        int valueEnd = valueStart;
        do { valueEnd = json.indexOf("\"", valueEnd + 1); } while (valueEnd != -1 && json.charAt(valueEnd - 1) == '\\');
        return json.substring(valueStart + 1, valueEnd);
    }

    private static int extractInt(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int startKey = json.indexOf(searchKey);
        if (startKey == -1) return 0;
        int valueStart = json.indexOf(":", startKey) + 1;
        int valueEnd = valueStart;
        while (valueEnd < json.length()) {
            char c = json.charAt(valueEnd);
            if (c == ',' || c == '}' || c == '\n' || c == '\r') break;
            valueEnd++;
        }
        try { return Integer.parseInt(json.substring(valueStart, valueEnd).trim()); } catch (Exception e) { return 0; }
    }

    private static List<String> extractList(String json, String key) {
        List<String> list = new ArrayList<>();
        String searchKey = "\"" + key + "\"";
        int startKey = json.indexOf(searchKey);
        if (startKey == -1) return list;
        int openBracket = json.indexOf("[", startKey);
        int closeBracket = json.indexOf("]", openBracket);
        if (openBracket == -1 || closeBracket == -1) return list;
        String content = json.substring(openBracket + 1, closeBracket).trim();
        if (content.isEmpty()) return list;
        for (String item : content.split(",")) {
            String clean = item.trim();
            if (clean.startsWith("\"")) clean = clean.substring(1, clean.length() - 1);
            if (!clean.isBlank()) list.add(clean);
        }
        return list;
    }
}