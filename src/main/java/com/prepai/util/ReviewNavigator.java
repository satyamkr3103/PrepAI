package com.prepai.util;

import com.prepai.model.ReviewFilter;
import com.prepai.model.ReviewItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReviewNavigator {

    private final List<ReviewItem> allItems;
    private final List<ReviewItem> correctItems;
    private final List<ReviewItem> incorrectItems;
    private ReviewFilter currentFilter;
    private List<ReviewItem> filteredItems;
    private int currentIndex;

    public ReviewNavigator(List<ReviewItem> items) {
        this.allItems = items != null ? Collections.unmodifiableList(new ArrayList<>(items)) : Collections.emptyList();
        List<ReviewItem> corr = new ArrayList<>();
        List<ReviewItem> incorr = new ArrayList<>();
        for (ReviewItem it : this.allItems) {
            if (it.isCorrect()) {
                corr.add(it);
            } else {
                incorr.add(it);
            }
        }
        this.correctItems = Collections.unmodifiableList(corr);
        this.incorrectItems = Collections.unmodifiableList(incorr);

        this.currentFilter = ReviewFilter.ALL;
        this.filteredItems = this.allItems;
        this.currentIndex = this.filteredItems.isEmpty() ? -1 : 0;
    }

    public ReviewFilter getCurrentFilter() {
        return currentFilter;
    }

    public List<ReviewItem> getFilteredItems() {
        return filteredItems;
    }

    public int getFilteredCount() {
        return filteredItems.size();
    }

    public int getCount(ReviewFilter filter) {
        return switch (filter) {
            case ALL -> allItems.size();
            case CORRECT -> correctItems.size();
            case INCORRECT -> incorrectItems.size();
        };
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public ReviewItem getCurrentItem() {
        if (currentIndex >= 0 && currentIndex < filteredItems.size()) {
            return filteredItems.get(currentIndex);
        }
        return null;
    }

    public boolean hasPrevious() {
        return currentIndex > 0;
    }

    public boolean hasNext() {
        return currentIndex >= 0 && currentIndex < filteredItems.size() - 1;
    }

    public boolean previous() {
        if (hasPrevious()) {
            currentIndex--;
            return true;
        }
        return false;
    }

    public boolean next() {
        if (hasNext()) {
            currentIndex++;
            return true;
        }
        return false;
    }

    public void selectPosition(int position) {
        for (int i = 0; i < filteredItems.size(); i++) {
            if (filteredItems.get(i).position() == position) {
                currentIndex = i;
                return;
            }
        }
        if (currentFilter != ReviewFilter.ALL) {
            for (ReviewItem it : allItems) {
                if (it.position() == position) {
                    setFilter(ReviewFilter.ALL);
                    selectPosition(position);
                    return;
                }
            }
        }
    }

    public void selectIndex(int index) {
        if (index >= 0 && index < filteredItems.size()) {
            currentIndex = index;
        }
    }

    public void setFilter(ReviewFilter filter) {
        if (this.currentFilter == filter) {
            return;
        }
        ReviewItem current = getCurrentItem();
        this.currentFilter = filter;
        this.filteredItems = switch (filter) {
            case ALL -> allItems;
            case CORRECT -> correctItems;
            case INCORRECT -> incorrectItems;
        };

        if (filteredItems.isEmpty()) {
            currentIndex = -1;
            return;
        }

        if (current != null) {
            int newIdx = -1;
            for (int i = 0; i < filteredItems.size(); i++) {
                if (filteredItems.get(i).position() == current.position()) {
                    newIdx = i;
                    break;
                }
            }
            if (newIdx >= 0) {
                currentIndex = newIdx;
                return;
            }
        }
        currentIndex = 0;
    }
}

