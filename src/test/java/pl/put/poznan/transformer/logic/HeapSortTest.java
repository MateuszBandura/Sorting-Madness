package pl.put.poznan.transformer.logic;

final class HeapSortTest extends SortAlgorithmContractTest {
    @Override
    protected <T> SortAlgorithm<T> algorithm() {
        return new HeapSort<>();
    }
}
