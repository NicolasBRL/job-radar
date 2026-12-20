package com.nicolas.jobradar.collection;

import java.util.List;

public record CollectionResult(int companies, int matching, int created, List<String> failures) {
}
