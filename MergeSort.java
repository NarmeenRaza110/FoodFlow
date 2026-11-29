
import java.util.ArrayList;

public class MergeSort {

    public void sort(ArrayList<Food> foods) {
        mergeSort(foods, 0, foods.size() - 1);
    }

    private void mergeSort(ArrayList<Food> foods, int left, int right) {

        if (left < right) {

            int mid = (left + right) / 2;

            mergeSort(foods, left, mid);
            mergeSort(foods, mid + 1, right);

            merge(foods, left, mid, right);
        }
    }

    private void merge(ArrayList<Food> foods, int left, int mid, int right) {

        ArrayList<Food> temp = new ArrayList<>();

        int i = left;
        int j = mid + 1;

        while (i <= mid && j <= right) {

            if (foods.get(i).getPrice() <= foods.get(j).getPrice()) {
                temp.add(foods.get(i));
                i++;
            } else {
                temp.add(foods.get(j));
                j++;
            }
        }

        while (i <= mid) {
            temp.add(foods.get(i));
            i++;
        }

        while (j <= right) {
            temp.add(foods.get(j));
            j++;
        }

        for (int k = 0; k < temp.size(); k++) {
            foods.set(left + k, temp.get(k));
        }
    }
}
