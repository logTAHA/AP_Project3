package ir.ac.kntu.util;

import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import org.simmetrics.StringMetric;
import org.simmetrics.metrics.StringMetrics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Search {
    public static List<ProductDtoUser> searchProductsUserSimple(List<ProductDtoUser> products, String search) {
        double minScore = 0.55d;
        if (products == null || products.isEmpty() || search == null || search.trim().isEmpty()) {
            return Collections.emptyList();
        }
        search = search.trim().toLowerCase();
        StringMetric metric = StringMetrics.jaroWinkler();
        List<ProductDtoUser> matches = new ArrayList<>();

        for (ProductDtoUser p : products) {
            if (p == null || p.getName() == null) {
                continue;
            }
            String productName = p.getName().trim().toLowerCase();
            if (productName.isEmpty()) {
                continue;
            }

            double compare = metric.compare(productName, search);
            p.setSearchScore(compare);
            if (compare >= minScore) {
                matches.add(p);
            }
        }
        matches.sort(Comparator.comparing(ProductDtoUser::getSearchScore).reversed());
        return matches;
    }

    public static List<ProductDtoUser> searchProductsUserAdvance(List<ProductDtoUser> products, String search) {
        double minScore = 0.6103d;
        if (products == null || products.isEmpty() || search == null || search.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String[] searchWords = search.trim().toLowerCase().split("\\s+");
        List<ProductDtoUser> matches = new ArrayList<>();

        for (ProductDtoUser p : products) {
            if (p == null || p.getName() == null) {
                continue;
            }

            String[] nameWords = p.getName().toLowerCase().trim().split("\\s+");
            if (nameWords.length == 0) {
                continue;
            }

            // 1 search -> name
            double score1 = compareArrays(searchWords, nameWords);

            // 2 name -> search
            double score2 = compareArrays(nameWords, searchWords);

            // Avg(1,2)
            double finalScore = (score1 + score2) / 2;
            p.setSearchScore(finalScore);
            if (finalScore >= minScore) {
                matches.add(p);
            }
        }
        matches.sort(Comparator.comparing(ProductDtoUser::getSearchScore).reversed());
        return matches;
    }

    private static double compareArrays(String[] source, String[] search) {
        StringMetric metric = StringMetrics.jaroWinkler();
        double sum = 0;
        int length = source.length;
        for (String w1 : source) {
            double best = 0;
            for (String w2 : search) {
                if (w1.equals(w2)) {
                    best = 1.0;
                    break;
                }
                if (best < 0.9 && w1.contains(w2)) {
                    best = 0.9;
                }
                if (best < 0.9) {
                    double temp = metric.compare(w1, w2);
                    if (temp > best) {
                        best = temp;
                    }
                }
            }
            if (best > 0.84) {
                sum += best * 2;
                length++;
                continue;
            }
            sum += best;
        }
        return sum / length;
    }
}
