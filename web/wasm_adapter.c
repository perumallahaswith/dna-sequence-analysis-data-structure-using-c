/* Browser-facing adapter around the original C data structures. */
#define main dna_console_main
#include "../DS_PROJECT_3SEM.c"
#undef main

static char result[16384];

const char *analyze(const char *sequence, const char *pattern, int k, const char *other) {
    size_t n = strlen(sequence), m = strlen(pattern), other_len = strlen(other);
    if (n == 0 || n >= MAX_LEN || m >= MAX_LEN || other_len >= MAX_LEN || k < 1 || k > 15 || (size_t)k > n)
        return "{\"error\":\"Invalid sequence or k-mer length.\"}";
    for (size_t i = 0; i < n; i++) if (!isValidDNAChar(sequence[i])) return "{\"error\":\"Invalid sequence.\"}";
    for (size_t i = 0; i < m; i++) if (!isValidDNAChar(pattern[i])) return "{\"error\":\"Invalid pattern.\"}";
    for (size_t i = 0; i < other_len; i++) if (!isValidDNAChar(other[i])) return "{\"error\":\"Invalid comparison sequence.\"}";
    int counts[4] = {0};
    char reverse[MAX_LEN];
    for (size_t i = 0; i < n; i++) {
        char c = sequence[i];
        counts[charToIndex(c)]++;
        reverse[n - i - 1] = c == 'A' ? 'T' : c == 'T' ? 'A' : c == 'C' ? 'G' : 'C';
    }
    reverse[n] = '\0';
    size_t pos = (size_t)snprintf(result, sizeof(result), "{\"length\":%d,\"counts\":{\"A\":%d,\"C\":%d,\"G\":%d,\"T\":%d},\"gc\":%.2f,\"reverse_complement\":\"%s\",\"matches\":[", (int)n, counts[0], counts[1], counts[2], counts[3], 100.0 * (counts[1] + counts[2]) / n, reverse);
    if (m) {
        int lps[MAX_LEN], i = 0, j = 0, first = 1;
        computeLPSArray((char *)pattern, (int)m, lps);
        while (i < (int)n) {
            if (pattern[j] == sequence[i]) { i++; j++; }
            if (j == (int)m) { pos += (size_t)snprintf(result + pos, sizeof(result) - pos, "%s%d", first ? "" : ",", i - j); first = 0; j = lps[j - 1]; }
            else if (i < (int)n && pattern[j] != sequence[i]) { if (j) j = lps[j - 1]; else i++; }
        }
    }
    pos += (size_t)snprintf(result + pos, sizeof(result) - pos, "],\"kmers\":[");
    initHashTable(); buildKmerFrequency((char *)sequence, k); buildHeapFromHash();
    int limit = heapSize < 5 ? heapSize : 5;
    for (int i = 0; i < limit; i++) {
        HeapNode node = heap[0];
        pos += (size_t)snprintf(result + pos, sizeof(result) - pos, "%s{\"pattern\":\"%s\",\"count\":%d}", i ? "," : "", node.pattern, node.count);
        heap[0] = heap[--heapSize]; heapifyDown(0);
    }
    freeHashTable();
    if (other_len) snprintf(result + pos, sizeof(result) - pos, "],\"comparison_cost\":%d}", similarityCost((char *)sequence, (char *)other));
    else snprintf(result + pos, sizeof(result) - pos, "],\"comparison_cost\":null}");
    return result;
}
