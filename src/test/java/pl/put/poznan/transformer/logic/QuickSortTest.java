package pl.put.poznan.transformer.logic;

final class QuickSortTest extends SortAlgorithmContractTest {
    @Override
    protected <T> SortAlgorithm<T> algorithm() {
        return new QuickSort<>();
    }
}
