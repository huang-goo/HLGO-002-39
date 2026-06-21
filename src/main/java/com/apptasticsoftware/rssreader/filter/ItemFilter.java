package com.apptasticsoftware.rssreader.filter;

import com.apptasticsoftware.rssreader.Item;

@FunctionalInterface
public interface ItemFilter {

    boolean test(Item item);
}
