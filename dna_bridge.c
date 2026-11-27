/* Web adapter: reuse the original data structures without changing its CLI. */
#define main dna_console_main
#include "DS_PROJECT_3SEM.c"
#undef main

static int read_line(char *buffer, size_t size) {
    if (!fgets(buffer, (int)size, stdin)) return 0;
    buffer[strcspn(buffer, "\r\n")] = '\0';
    return 1;
}

int main(void) {
    char seq[MAX_LEN], pattern[MAX_LEN], other[MAX_LEN], kline[16];
    if (!read_line(seq, sizeof(seq)) || !read_line(pattern, sizeof(pattern)) ||
        !read_line(kline, sizeof(kline)) || !read_line(other, sizeof(other))) return 1;
    int n = (int)strlen(seq), m = (int)strlen(pattern), k = atoi(kline);
    if (n < 1 || k < 1 || k > 15 || k > n) return 1;
    for (int i = 0; i < n; i++) if (!isValidDNAChar(seq[i])) return 1;
    for (int i = 0; i < m; i++) if (!isValidDNAChar(pattern[i])) return 1;
    for (int i = 0; other[i]; i++) if (!isValidDNAChar(other[i])) return 1;
    int counts[4] = {0};
    char reverse[MAX_LEN];
    for (int i = 0; i < n; i++) {
        char c = seq[i];
        counts[charToIndex(c)]++;
        reverse[n - i - 1] = c == 'A' ? 'T' : c == 'T' ? 'A' : c == 'C' ? 'G' : 'C';
    }
    reverse[n] = '\0';
    printf("{\"length\":%d,\"counts\":{\"A\":%d,\"C\":%d,\"G\":%d,\"T\":%d},\"gc\":%.2f,\"reverse_complement\":\"%s\",\"matches\":[", n, counts[0], counts[1], counts[2], counts[3], 100.0 * (counts[1] + counts[2]) / n, reverse);
    if (m > 0) {
        int lps[MAX_LEN], i = 0, j = 0, first = 1;
        computeLPSArray(pattern, m, lps);
        while (i < n) {
            if (pattern[j] == seq[i]) { i++; j++; }
            if (j == m) { printf("%s%d", first ? "" : ",", i - j); first = 0; j = lps[j - 1]; }
            else if (i < n && pattern[j] != seq[i]) { if (j) j = lps[j - 1]; else i++; }
        }
    }
    printf("],\"kmers\":[");
    initHashTable(); buildKmerFrequency(seq, k); buildHeapFromHash();
    int limit = heapSize < 5 ? heapSize : 5;
    for (int i = 0; i < limit; i++) {
        HeapNode node = heap[0];
        printf("%s{\"pattern\":\"%s\",\"count\":%d}", i ? "," : "", node.pattern, node.count);
        heap[0] = heap[--heapSize]; heapifyDown(0);
    }
    freeHashTable();
    printf("],\"comparison_cost\":");
    if (other[0]) printf("%d", similarityCost(seq, other)); else printf("null");
    printf("}\n");
    return 0;
}
