package com.nicolas.jobradar.collection;

import com.nicolas.jobradar.company.Ats;
import com.nicolas.jobradar.posting.CollectedPosting;

import java.util.List;

public interface JobBoardClient {
    Ats ats();

    List<CollectedPosting> fetchPostings(String slug);
}
