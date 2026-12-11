# Benchmark Results Summary

## Hardware & Software Environment

- **Timestamp (UTC)**: 2026-12-11T04:38:33.857639Z
- **OS / Arch**: Mac OS X 27.3 (aarch64)
- **Java**: 26.0.2 (Java HotSpot(TM) 64-Bit Server VM)
- **Available Processors**: 10
- **Max JVM Heap**: 4096 MiB
- **Protocol**: 2 warmup runs + 7 measured runs per cell, seed `2026140`

## Summary Table

| Distribution | n | Algorithm | Median | Mean | p95 | Comparisons | Char Comparisons | Moves | Status |
|---|---:|---|---:|---:|---:|---:|---:|---:|---|
| RANDOM | 250 | InsertionSort | 1.780 ms | 2.045 ms | 2.879 ms | 15,262 | 992,391 | 15,260 | PASS |
| RANDOM | 250 | MergeSort | 0.259 ms | 0.264 ms | 0.287 ms | 1,849 | 120,526 | 3,662 | PASS |
| RANDOM | 250 | QuickSort | 0.367 ms | 0.384 ms | 0.487 ms | 2,760 | 187,999 | 1,623 | PASS |
| RANDOM | 250 | HeapSort | 0.420 ms | 0.432 ms | 0.492 ms | 3,201 | 208,422 | 5,295 | PASS |
| RANDOM | 250 | NaturalMergeSort | 0.298 ms | 0.297 ms | 0.299 ms | 1,675 | 109,209 | 3,514 | PASS |
| RANDOM | 1000 | InsertionSort | 25.145 ms | 25.160 ms | 25.409 ms | 251,051 | 16,323,419 | 251,046 | PASS |
| RANDOM | 1000 | MergeSort | 1.499 ms | 1.627 ms | 2.244 ms | 9,358 | 611,435 | 18,592 | PASS |
| RANDOM | 1000 | QuickSort | 1.751 ms | 1.755 ms | 1.826 ms | 13,051 | 885,459 | 8,187 | PASS |
| RANDOM | 1000 | HeapSort | 2.207 ms | 2.287 ms | 2.656 ms | 16,871 | 1,099,933 | 27,255 | PASS |
| RANDOM | 1000 | NaturalMergeSort | 1.260 ms | 1.286 ms | 1.444 ms | 8,719 | 569,911 | 18,273 | PASS |
| RANDOM | 4000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| RANDOM | 4000 | MergeSort | 7.234 ms | 7.140 ms | 7.656 ms | 45,420 | 2,973,885 | 90,176 | PASS |
| RANDOM | 4000 | QuickSort | 8.096 ms | 8.236 ms | 8.846 ms | 63,931 | 4,318,456 | 37,065 | PASS |
| RANDOM | 4000 | HeapSort | 10.578 ms | 10.697 ms | 11.660 ms | 83,497 | 5,449,662 | 133,209 | PASS |
| RANDOM | 4000 | NaturalMergeSort | 6.200 ms | 6.191 ms | 6.212 ms | 42,802 | 2,803,687 | 90,399 | PASS |
| RANDOM | 16000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| RANDOM | 16000 | MergeSort | 33.806 ms | 33.835 ms | 35.055 ms | 213,604 | 14,018,112 | 425,106 | PASS |
| RANDOM | 16000 | QuickSort | 37.744 ms | 37.736 ms | 38.061 ms | 297,842 | 20,087,695 | 171,408 | PASS |
| RANDOM | 16000 | HeapSort | 45.446 ms | 46.781 ms | 54.731 ms | 397,750 | 25,991,095 | 628,062 | PASS |
| RANDOM | 16000 | NaturalMergeSort | 29.892 ms | 29.883 ms | 30.140 ms | 203,302 | 13,348,707 | 425,420 | PASS |
| SORTED | 250 | InsertionSort | 0.047 ms | 0.047 ms | 0.048 ms | 249 | 28,334 | 0 | PASS |
| SORTED | 250 | MergeSort | 0.060 ms | 0.060 ms | 0.061 ms | 249 | 28,334 | 0 | PASS |
| SORTED | 250 | QuickSort | 0.507 ms | 0.508 ms | 0.517 ms | 2,380 | 273,350 | 0 | PASS |
| SORTED | 250 | HeapSort | 0.661 ms | 0.668 ms | 0.734 ms | 3,363 | 380,345 | 5,784 | PASS |
| SORTED | 250 | NaturalMergeSort | 0.061 ms | 0.062 ms | 0.068 ms | 249 | 28,334 | 0 | PASS |
| SORTED | 1000 | InsertionSort | 0.187 ms | 0.188 ms | 0.192 ms | 999 | 113,941 | 0 | PASS |
| SORTED | 1000 | MergeSort | 0.240 ms | 0.241 ms | 0.244 ms | 999 | 113,941 | 0 | PASS |
| SORTED | 1000 | QuickSort | 2.416 ms | 2.497 ms | 2.910 ms | 11,532 | 1,323,275 | 0 | PASS |
| SORTED | 1000 | HeapSort | 3.231 ms | 3.301 ms | 3.472 ms | 17,583 | 1,989,440 | 29,124 | PASS |
| SORTED | 1000 | NaturalMergeSort | 0.227 ms | 0.227 ms | 0.240 ms | 999 | 113,941 | 0 | PASS |
| SORTED | 4000 | InsertionSort | 0.764 ms | 0.778 ms | 0.833 ms | 3,999 | 457,372 | 0 | PASS |
| SORTED | 4000 | MergeSort | 0.964 ms | 1.013 ms | 1.189 ms | 3,999 | 457,372 | 0 | PASS |
| SORTED | 4000 | QuickSort | 11.699 ms | 11.881 ms | 13.452 ms | 54,140 | 6,209,978 | 0 | PASS |
| SORTED | 4000 | HeapSort | 15.955 ms | 15.952 ms | 16.071 ms | 86,576 | 9,798,772 | 141,426 | PASS |
| SORTED | 4000 | NaturalMergeSort | 0.906 ms | 0.896 ms | 0.938 ms | 3,999 | 457,372 | 0 | PASS |
| SORTED | 16000 | InsertionSort | 3.126 ms | 3.124 ms | 3.199 ms | 15,999 | 1,836,564 | 0 | PASS |
| SORTED | 16000 | MergeSort | 4.459 ms | 4.308 ms | 4.621 ms | 15,999 | 1,836,564 | 0 | PASS |
| SORTED | 16000 | QuickSort | 52.091 ms | 52.125 ms | 52.537 ms | 248,572 | 28,517,420 | 0 | PASS |
| SORTED | 16000 | HeapSort | 75.353 ms | 75.295 ms | 75.499 ms | 410,921 | 46,527,775 | 661,140 | PASS |
| SORTED | 16000 | NaturalMergeSort | 3.462 ms | 3.739 ms | 4.934 ms | 15,999 | 1,836,564 | 0 | PASS |
| REVERSE_SORTED | 250 | InsertionSort | 5.506 ms | 5.675 ms | 6.019 ms | 31,125 | 3,517,629 | 31,374 | PASS |
| REVERSE_SORTED | 250 | MergeSort | 0.368 ms | 0.357 ms | 0.369 ms | 1,232 | 139,643 | 3,988 | PASS |
| REVERSE_SORTED | 250 | QuickSort | 0.496 ms | 0.525 ms | 0.665 ms | 2,381 | 273,464 | 381 | PASS |
| REVERSE_SORTED | 250 | HeapSort | 0.547 ms | 0.546 ms | 0.549 ms | 3,007 | 340,258 | 4,773 | PASS |
| REVERSE_SORTED | 250 | NaturalMergeSort | 0.061 ms | 0.061 ms | 0.067 ms | 249 | 28,334 | 375 | PASS |
| REVERSE_SORTED | 1000 | InsertionSort | 98.384 ms | 97.845 ms | 99.471 ms | 499,500 | 56,451,663 | 500,499 | PASS |
| REVERSE_SORTED | 1000 | MergeSort | 1.518 ms | 1.561 ms | 1.803 ms | 5,931 | 673,320 | 19,952 | PASS |
| REVERSE_SORTED | 1000 | QuickSort | 2.410 ms | 2.432 ms | 2.513 ms | 11,533 | 1,323,389 | 1,506 | PASS |
| REVERSE_SORTED | 1000 | HeapSort | 2.963 ms | 2.981 ms | 3.172 ms | 15,965 | 1,807,618 | 24,948 | PASS |
| REVERSE_SORTED | 1000 | NaturalMergeSort | 0.228 ms | 0.229 ms | 0.236 ms | 999 | 113,941 | 1,500 | PASS |
| REVERSE_SORTED | 4000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| REVERSE_SORTED | 4000 | MergeSort | 7.070 ms | 7.502 ms | 8.471 ms | 27,727 | 3,152,138 | 95,808 | PASS |
| REVERSE_SORTED | 4000 | QuickSort | 11.322 ms | 11.289 ms | 11.392 ms | 54,141 | 6,210,093 | 6,006 | PASS |
| REVERSE_SORTED | 4000 | HeapSort | 14.853 ms | 14.862 ms | 14.973 ms | 80,151 | 9,078,857 | 124,308 | PASS |
| REVERSE_SORTED | 4000 | NaturalMergeSort | 0.876 ms | 0.888 ms | 0.952 ms | 3,999 | 457,372 | 6,000 | PASS |
| REVERSE_SORTED | 16000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| REVERSE_SORTED | 16000 | MergeSort | 32.507 ms | 32.857 ms | 34.846 ms | 126,911 | 14,450,886 | 447,232 | PASS |
| REVERSE_SORTED | 16000 | QuickSort | 51.750 ms | 51.860 ms | 52.381 ms | 248,573 | 28,517,535 | 24,006 | PASS |
| REVERSE_SORTED | 16000 | HeapSort | 71.310 ms | 71.304 ms | 71.471 ms | 384,387 | 43,562,314 | 593,628 | PASS |
| REVERSE_SORTED | 16000 | NaturalMergeSort | 3.365 ms | 3.404 ms | 3.755 ms | 15,999 | 1,836,564 | 24,000 | PASS |
| MANY_EQUAL_KEYS | 250 | InsertionSort | 5.362 ms | 5.366 ms | 5.392 ms | 13,941 | 3,459,304 | 13,909 | PASS |
| MANY_EQUAL_KEYS | 250 | MergeSort | 0.995 ms | 0.971 ms | 1.013 ms | 1,752 | 439,872 | 3,530 | PASS |
| MANY_EQUAL_KEYS | 250 | QuickSort | 1.166 ms | 1.223 ms | 1.464 ms | 2,671 | 676,336 | 2,061 | PASS |
| MANY_EQUAL_KEYS | 250 | HeapSort | 1.201 ms | 1.215 ms | 1.330 ms | 3,002 | 750,912 | 4,728 | PASS |
| MANY_EQUAL_KEYS | 250 | NaturalMergeSort | 0.775 ms | 0.784 ms | 0.830 ms | 1,623 | 407,760 | 3,252 | PASS |
| MANY_EQUAL_KEYS | 1000 | InsertionSort | 82.888 ms | 82.980 ms | 83.592 ms | 217,238 | 53,882,960 | 217,121 | PASS |
| MANY_EQUAL_KEYS | 1000 | MergeSort | 4.685 ms | 4.696 ms | 4.775 ms | 8,987 | 2,257,904 | 18,326 | PASS |
| MANY_EQUAL_KEYS | 1000 | QuickSort | 5.505 ms | 5.526 ms | 5.682 ms | 12,666 | 3,215,008 | 10,938 | PASS |
| MANY_EQUAL_KEYS | 1000 | HeapSort | 6.083 ms | 6.102 ms | 6.194 ms | 15,454 | 3,865,488 | 24,177 | PASS |
| MANY_EQUAL_KEYS | 1000 | NaturalMergeSort | 3.998 ms | 4.023 ms | 4.171 ms | 8,403 | 2,113,200 | 17,323 | PASS |
| MANY_EQUAL_KEYS | 4000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| MANY_EQUAL_KEYS | 4000 | MergeSort | 22.685 ms | 22.736 ms | 23.293 ms | 43,578 | 10,956,384 | 89,378 | PASS |
| MANY_EQUAL_KEYS | 4000 | QuickSort | 25.215 ms | 25.259 ms | 25.533 ms | 58,381 | 14,839,688 | 55,548 | PASS |
| MANY_EQUAL_KEYS | 4000 | HeapSort | 29.877 ms | 29.896 ms | 29.966 ms | 75,677 | 18,927,160 | 117,285 | PASS |
| MANY_EQUAL_KEYS | 4000 | NaturalMergeSort | 19.463 ms | 19.494 ms | 19.764 ms | 41,167 | 10,358,664 | 86,204 | PASS |
| MANY_EQUAL_KEYS | 16000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| MANY_EQUAL_KEYS | 16000 | MergeSort | 105.029 ms | 105.422 ms | 106.910 ms | 203,757 | 51,255,264 | 421,252 | PASS |
| MANY_EQUAL_KEYS | 16000 | QuickSort | 114.676 ms | 114.939 ms | 116.074 ms | 266,072 | 67,682,904 | 269,550 | PASS |
| MANY_EQUAL_KEYS | 16000 | HeapSort | 140.906 ms | 141.308 ms | 142.421 ms | 357,497 | 89,405,752 | 551,772 | PASS |
| MANY_EQUAL_KEYS | 16000 | NaturalMergeSort | 91.196 ms | 91.274 ms | 91.910 ms | 193,926 | 48,818,176 | 409,059 | PASS |
| LONG_COMMON_PREFIX | 250 | InsertionSort | 23.935 ms | 23.937 ms | 24.023 ms | 15,378 | 15,762,847 | 15,377 | PASS |
| LONG_COMMON_PREFIX | 250 | MergeSort | 3.862 ms | 4.057 ms | 5.017 ms | 1,838 | 1,884,304 | 3,676 | PASS |
| LONG_COMMON_PREFIX | 250 | QuickSort | 4.711 ms | 4.719 ms | 4.758 ms | 2,727 | 2,799,665 | 1,632 | PASS |
| LONG_COMMON_PREFIX | 250 | HeapSort | 4.993 ms | 5.046 ms | 5.254 ms | 3,207 | 3,287,547 | 5,328 | PASS |
| LONG_COMMON_PREFIX | 250 | NaturalMergeSort | 3.151 ms | 3.166 ms | 3.227 ms | 1,673 | 1,715,172 | 3,557 | PASS |
| LONG_COMMON_PREFIX | 1000 | InsertionSort | 400.479 ms | 400.989 ms | 405.826 ms | 255,425 | 261,815,701 | 255,420 | PASS |
| LONG_COMMON_PREFIX | 1000 | MergeSort | 20.018 ms | 20.260 ms | 23.432 ms | 9,362 | 9,599,225 | 18,620 | PASS |
| LONG_COMMON_PREFIX | 1000 | QuickSort | 23.132 ms | 23.338 ms | 25.035 ms | 13,125 | 13,474,167 | 8,040 | PASS |
| LONG_COMMON_PREFIX | 1000 | HeapSort | 26.362 ms | 26.388 ms | 26.515 ms | 16,872 | 17,297,159 | 27,210 | PASS |
| LONG_COMMON_PREFIX | 1000 | NaturalMergeSort | 16.414 ms | 16.419 ms | 16.465 ms | 8,727 | 8,948,336 | 18,626 | PASS |
| LONG_COMMON_PREFIX | 4000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| LONG_COMMON_PREFIX | 4000 | MergeSort | 93.666 ms | 93.736 ms | 94.321 ms | 45,364 | 46,519,705 | 90,282 | PASS |
| LONG_COMMON_PREFIX | 4000 | QuickSort | 110.358 ms | 112.146 ms | 125.055 ms | 63,127 | 64,803,039 | 37,323 | PASS |
| LONG_COMMON_PREFIX | 4000 | HeapSort | 131.694 ms | 131.980 ms | 132.813 ms | 83,577 | 85,688,781 | 133,227 | PASS |
| LONG_COMMON_PREFIX | 4000 | NaturalMergeSort | 82.466 ms | 82.559 ms | 83.607 ms | 42,871 | 43,964,339 | 90,282 | PASS |
| LONG_COMMON_PREFIX | 16000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| LONG_COMMON_PREFIX | 16000 | MergeSort | 454.745 ms | 457.955 ms | 468.144 ms | 213,887 | 219,368,411 | 425,698 | PASS |
| LONG_COMMON_PREFIX | 16000 | QuickSort | 517.531 ms | 522.873 ms | 554.825 ms | 290,747 | 298,475,569 | 172,818 | PASS |
| LONG_COMMON_PREFIX | 16000 | HeapSort | 653.271 ms | 652.811 ms | 659.566 ms | 397,581 | 407,658,297 | 627,324 | PASS |
| LONG_COMMON_PREFIX | 16000 | NaturalMergeSort | 408.799 ms | 407.948 ms | 422.761 ms | 203,296 | 208,512,727 | 425,418 | PASS |
| MEDIAN_OF_THREE_KILLER | 250 | InsertionSort | 3.919 ms | 3.945 ms | 4.082 ms | 15,749 | 2,368,822 | 15,624 | PASS |
| MEDIAN_OF_THREE_KILLER | 250 | MergeSort | 0.311 ms | 0.311 ms | 0.314 ms | 927 | 140,429 | 2,244 | PASS |
| MEDIAN_OF_THREE_KILLER | 250 | QuickSort | 1.215 ms | 1.215 ms | 1.226 ms | 4,378 | 660,795 | 1,518 | PASS |
| MEDIAN_OF_THREE_KILLER | 250 | HeapSort | 0.835 ms | 0.868 ms | 0.967 ms | 3,303 | 498,216 | 5,418 | PASS |
| MEDIAN_OF_THREE_KILLER | 250 | NaturalMergeSort | 0.147 ms | 0.157 ms | 0.198 ms | 498 | 75,616 | 686 | PASS |
| MEDIAN_OF_THREE_KILLER | 1000 | InsertionSort | 65.383 ms | 65.312 ms | 65.528 ms | 250,499 | 37,603,240 | 249,999 | PASS |
| MEDIAN_OF_THREE_KILLER | 1000 | MergeSort | 1.431 ms | 1.443 ms | 1.491 ms | 4,214 | 637,652 | 10,976 | PASS |
| MEDIAN_OF_THREE_KILLER | 1000 | QuickSort | 8.209 ms | 8.385 ms | 9.560 ms | 25,064 | 3,777,280 | 7,428 | PASS |
| MEDIAN_OF_THREE_KILLER | 1000 | HeapSort | 4.399 ms | 4.409 ms | 4.486 ms | 17,264 | 2,598,722 | 27,720 | PASS |
| MEDIAN_OF_THREE_KILLER | 1000 | NaturalMergeSort | 0.602 ms | 0.607 ms | 0.643 ms | 1,998 | 303,370 | 2,747 | PASS |
| MEDIAN_OF_THREE_KILLER | 4000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| MEDIAN_OF_THREE_KILLER | 4000 | MergeSort | 6.465 ms | 6.476 ms | 6.618 ms | 18,862 | 2,849,498 | 51,904 | PASS |
| MEDIAN_OF_THREE_KILLER | 4000 | QuickSort | 41.260 ms | 42.379 ms | 46.589 ms | 139,218 | 20,893,070 | 34,416 | PASS |
| MEDIAN_OF_THREE_KILLER | 4000 | HeapSort | 21.633 ms | 21.681 ms | 21.852 ms | 85,155 | 12,768,062 | 135,090 | PASS |
| MEDIAN_OF_THREE_KILLER | 4000 | NaturalMergeSort | 2.426 ms | 2.441 ms | 2.561 ms | 7,998 | 1,214,370 | 10,997 | PASS |
| MEDIAN_OF_THREE_KILLER | 16000 | InsertionSort | SKIPPED (O(n^2)) | - | - | - | - | - | - |
| MEDIAN_OF_THREE_KILLER | 16000 | MergeSort | 28.429 ms | 28.716 ms | 29.794 ms | 83,454 | 12,588,880 | 239,616 | PASS |
| MEDIAN_OF_THREE_KILLER | 16000 | QuickSort | 203.224 ms | 211.961 ms | 267.065 ms | 713,055 | 106,660,600 | 160,758 | PASS |
| MEDIAN_OF_THREE_KILLER | 16000 | HeapSort | 103.159 ms | 103.085 ms | 103.495 ms | 404,932 | 60,504,530 | 635,748 | PASS |
| MEDIAN_OF_THREE_KILLER | 16000 | NaturalMergeSort | 9.718 ms | 9.791 ms | 10.198 ms | 31,998 | 4,858,370 | 43,997 | PASS |
