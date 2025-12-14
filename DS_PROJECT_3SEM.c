#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <ctype.h>

#define MAX_SEQS 20
#define MAX_LEN 256
#define TABLE_SIZE 101
#define MAX_KMER 16
#define TOP_K 5

/******************* GLOBAL DNA STORAGE *******************/
char sequences[MAX_SEQS][MAX_LEN];
int seqCount = 0;

/******************* UTILS *******************/
int isValidDNAChar(char c) {
    c = toupper(c);
    return (c == 'A' || c == 'C' || c == 'G' || c == 'T');
}

void toUpperStr(char *s) {
    for (int i = 0; s[i]; i++) s[i] = toupper(s[i]);
}

/**********************************************************
 * 1) KMP PATTERN MATCHING FOR DNA SEARCH
 **********************************************************/
void computeLPSArray(char *pat, int M, int *lps) {
    int len = 0;
    lps[0] = 0;
    int i = 1;
    while (i < M) {
        if (pat[i] == pat[len]) {
            len++;
            lps[i] = len;
            i++;
        } else {
            if (len != 0) {
                len = lps[len - 1];
            } else {
                lps[i] = 0;
                i++;
            }
        }
    }
}

void KMPSearch(char *pat, char *txt) {
    int M = strlen(pat);
    int N = strlen(txt);
    int *lps = (int *)malloc(M * sizeof(int));
    if (!lps) {
        printf("Memory error in KMP.\n");
        return;
    }

    computeLPSArray(pat, M, lps);

    int i = 0; // index for txt
    int j = 0; // index for pat
    int found = 0;

    while (i < N) {
        if (pat[j] == txt[i]) {
            i++;
            j++;
        }
        if (j == M) {
            printf("Pattern found at index %d\n", i - j);
            found = 1;
            j = lps[j - 1];
        } else if (i < N && pat[j] != txt[i]) {
            if (j != 0)
                j = lps[j - 1];
            else
                i++;
        }
    }

    if (!found) {
        printf("Pattern not found in this DNA sequence.\n");
    }

    free(lps);
}

/**********************************************************
 * 2) TRIE FOR DNA SEQUENCES (A,C,G,T)
 **********************************************************/
typedef struct TrieNode {
    struct TrieNode *children[4];
    int endOfSequence;
} TrieNode;

int charToIndex(char c) {
    c = toupper(c);
    if (c == 'A') return 0;
    if (c == 'C') return 1;
    if (c == 'G') return 2;
    if (c == 'T') return 3;
    return -1;
}

TrieNode* createTrieNode() {
    TrieNode *node = (TrieNode *)malloc(sizeof(TrieNode));
    if (!node) {
        printf("Memory error creating trie node.\n");
        exit(1);
    }
    for (int i = 0; i < 4; i++)
        node->children[i] = NULL;
    node->endOfSequence = 0;
    return node;
}

void insertTrie(TrieNode *root, char *key) {
    TrieNode *crawler = root;
    for (int i = 0; key[i] != '\0'; i++) {
        int idx = charToIndex(key[i]);
        if (idx == -1) continue;
        if (!crawler->children[idx])
            crawler->children[idx] = createTrieNode();
        crawler = crawler->children[idx];
    }
    crawler->endOfSequence++;
}

int searchPrefixTrie(TrieNode *root, char *prefix) {
    TrieNode *crawler = root;
    for (int i = 0; prefix[i] != '\0'; i++) {
        int idx = charToIndex(prefix[i]);
        if (idx == -1) return 0;
        if (!crawler->children[idx])
            return 0;
        crawler = crawler->children[idx];
    }

    // Count all sequences under this node
    int count = 0;
    // DFS stack
    TrieNode *stack[1000];
    int top = 0;
    stack[top++] = crawler;

    while (top > 0) {
        TrieNode *node = stack[--top];
        if (node->endOfSequence > 0)
            count += node->endOfSequence;
        for (int i = 0; i < 4; i++) {
            if (node->children[i])
                stack[top++] = node->children[i];
        }
    }
    return count;
}

void freeTrie(TrieNode *root) {
    if (!root) return;
    for (int i = 0; i < 4; i++)
        freeTrie(root->children[i]);
    free(root);
}

/**********************************************************
 * 3) HASH TABLE FOR K-MER (PATTERN) FREQUENCY
 **********************************************************/
typedef struct HashNode {
    char pattern[MAX_KMER];
    int count;
    struct HashNode *next;
} HashNode;

HashNode *hashTable[TABLE_SIZE];

unsigned int hashFunc(char *str) {
    unsigned long hash = 5381;
    int c;
    while ((c = *str++))
        hash = ((hash << 5) + hash) + c;
    return (unsigned int)(hash % TABLE_SIZE);
}

void initHashTable() {
    for (int i = 0; i < TABLE_SIZE; i++)
        hashTable[i] = NULL;
}

void insertOrIncrement(char *pattern) {
    unsigned int index = hashFunc(pattern);
    HashNode *curr = hashTable[index];

    while (curr) {
        if (strcmp(curr->pattern, pattern) == 0) {
            curr->count++;
            return;
        }
        curr = curr->next;
    }

    HashNode *newNode = (HashNode *)malloc(sizeof(HashNode));
    strcpy(newNode->pattern, pattern);
    newNode->count = 1;
    newNode->next = hashTable[index];
    hashTable[index] = newNode;
}

void buildKmerFrequency(char *seq, int k) {
    int n = strlen(seq);
    if (k <= 0 || k > n) {
        printf("Invalid k for k-mer.\n");
        return;
    }
    for (int i = 0; i <= n - k; i++) {
        char temp[MAX_KMER];
        strncpy(temp, seq + i, k);
        temp[k] = '\0';
        insertOrIncrement(temp);
    }
}

void freeHashTable() {
    for (int i = 0; i < TABLE_SIZE; i++) {
        HashNode *curr = hashTable[i];
        while (curr) {
            HashNode *tmp = curr;
            curr = curr->next;
            free(tmp);
        }
        hashTable[i] = NULL;
    }
}

/**********************************************************
 * 4) MAX-HEAP FOR TOP-K MOST FREQUENT PATTERNS
 **********************************************************/
typedef struct {
    char pattern[MAX_KMER];
    int count;
} HeapNode;

HeapNode heap[1000];
int heapSize = 0;

void swapHeapNodes(HeapNode *a, HeapNode *b) {
    HeapNode temp = *a;
    *a = *b;
    *b = temp;
}

void heapifyUp(int idx) {
    while (idx > 0) {
        int parent = (idx - 1) / 2;
        if (heap[parent].count < heap[idx].count) {
            swapHeapNodes(&heap[parent], &heap[idx]);
            idx = parent;
        } else break;
    }
}

void heapifyDown(int idx) {
    while (1) {
        int left = 2 * idx + 1;
        int right = 2 * idx + 2;
        int largest = idx;

        if (left < heapSize && heap[left].count > heap[largest].count)
            largest = left;
        if (right < heapSize && heap[right].count > heap[largest].count)
            largest = right;

        if (largest != idx) {
            swapHeapNodes(&heap[idx], &heap[largest]);
            idx = largest;
        } else break;
    }
}

void insertHeap(char *pattern, int count) {
    strcpy(heap[heapSize].pattern, pattern);
    heap[heapSize].count = count;
    heapifyUp(heapSize);
    heapSize++;
}

void buildHeapFromHash() {
    heapSize = 0;
    for (int i = 0; i < TABLE_SIZE; i++) {
        HashNode *curr = hashTable[i];
        while (curr) {
            insertHeap(curr->pattern, curr->count);
            curr = curr->next;
        }
    }
}

void printTopKPatterns(int k) {
    if (heapSize == 0) {
        printf("No patterns in heap.\n");
        return;
    }
    if (k > heapSize) k = heapSize;

    printf("Top %d most frequent patterns:\n", k);
    for (int i = 0; i < k; i++) {
        HeapNode root = heap[0];
        printf("%s -> %d\n", root.pattern, root.count);
        heap[0] = heap[heapSize - 1];
        heapSize--;
        heapifyDown(0);
    }
}

/**********************************************************
 * 5) GRAPH + KRUSKAL MST FOR DNA SEQUENCE SIMILARITY
 **********************************************************/
typedef struct {
    int u, v;
    int weight;
} Edge;

int parentDSU[MAX_SEQS];

int findSet(int x) {
    if (parentDSU[x] != x)
        parentDSU[x] = findSet(parentDSU[x]);
    return parentDSU[x];
}

void unionSet(int a, int b) {
    a = findSet(a);
    b = findSet(b);
    if (a != b)
        parentDSU[b] = a;
}

int edgeCompare(const void *a, const void *b) {
    Edge *e1 = (Edge *)a;
    Edge *e2 = (Edge *)b;
    return e1->weight - e2->weight; // sort ascending
}

// Simple dissimilarity: cost = length - matches at same position
int similarityCost(char *s1, char *s2) {
    int len1 = strlen(s1);
    int len2 = strlen(s2);
    int minLen = len1 < len2 ? len1 : len2;
    int matches = 0;
    for (int i = 0; i < minLen; i++) {
        if (s1[i] == s2[i]) matches++;
    }
    int maxLen = len1 > len2 ? len1 : len2;
    return maxLen - matches; // smaller cost => more similar
}

void buildMST() {
    if (seqCount < 2) {
        printf("Need at least 2 DNA sequences for MST.\n");
        return;
    }

    Edge edges[MAX_SEQS * MAX_SEQS];
    int edgeCount = 0;

    for (int i = 0; i < seqCount; i++) {
        for (int j = i + 1; j < seqCount; j++) {
            edges[edgeCount].u = i;
            edges[edgeCount].v = j;
            edges[edgeCount].weight = similarityCost(sequences[i], sequences[j]);
            edgeCount++;
        }
    }

    for (int i = 0; i < seqCount; i++)
        parentDSU[i] = i;

    qsort(edges, edgeCount, sizeof(Edge), edgeCompare);

    printf("Minimal Mutation / Similarity MST:\n");
    int edgesUsed = 0;
    int totalCost = 0;

    for (int i = 0; i < edgeCount && edgesUsed < seqCount - 1; i++) {
        int u = edges[i].u;
        int v = edges[i].v;
        int w = edges[i].weight;

        if (findSet(u) != findSet(v)) {
            unionSet(u, v);
            edgesUsed++;
            totalCost += w;
            printf("Seq%d <--> Seq%d  cost=%d\n", u, v, w);
        }
    }

    printf("Total MST cost = %d (lower => more overall similarity).\n", totalCost);
}

/**********************************************************
 * MENU FUNCTIONS
 **********************************************************/
void addDNASequence() {
    if (seqCount >= MAX_SEQS) {
        printf("Sequence storage full.\n");
        return;
    }
    char buffer[MAX_LEN];
    printf("Enter DNA sequence (A,C,G,T only): ");
    scanf("%s", buffer);
    toUpperStr(buffer);

    for (int i = 0; buffer[i]; i++) {
        if (!isValidDNAChar(buffer[i])) {
            printf("Invalid DNA sequence. Only A,C,G,T allowed.\n");
            return;
        }
    }

    strcpy(sequences[seqCount], buffer);
    printf("Stored as sequence index %d.\n", seqCount);
    seqCount++;
}

void listDNASequences() {
    if (seqCount == 0) {
        printf("No DNA sequences stored.\n");
        return;
    }
    printf("Stored DNA sequences:\n");
    for (int i = 0; i < seqCount; i++) {
        printf("Seq%d: %s\n", i, sequences[i]);
    }
}

void patternSearchMenu() {
    if (seqCount == 0) {
        printf("No sequences available.\n");
        return;
    }
    int idx;
    char pat[MAX_LEN];
    listDNASequences();
    printf("Choose sequence index: ");
    scanf("%d", &idx);
    if (idx < 0 || idx >= seqCount) {
        printf("Invalid index.\n");
        return;
    }
    printf("Enter pattern to search: ");
    scanf("%s", pat);
    toUpperStr(pat);
    KMPSearch(pat, sequences[idx]);
}

void trieMenu() {
    if (seqCount == 0) {
        printf("No sequences to build trie.\n");
        return;
    }
    TrieNode *root = createTrieNode();
    for (int i = 0; i < seqCount; i++) {
        insertTrie(root, sequences[i]);
    }
    printf("Trie built from all sequences.\n");

    char prefix[MAX_LEN];
    printf("Enter prefix to search: ");
    scanf("%s", prefix);
    toUpperStr(prefix);

    int count = searchPrefixTrie(root, prefix);
    printf("Number of sequences starting with '%s' = %d\n", prefix, count);

    freeTrie(root);
}

void kmerMenu() {
    if (seqCount == 0) {
        printf("No sequences available.\n");
        return;
    }
    int idx, k;
    listDNASequences();
    printf("Choose sequence index for k-mer frequency: ");
    scanf("%d", &idx);
    if (idx < 0 || idx >= seqCount) {
        printf("Invalid index.\n");
        return;
    }
    printf("Enter k (k-mer length, <= %d): ", MAX_KMER - 1);
    scanf("%d", &k);

    initHashTable();
    buildKmerFrequency(sequences[idx], k);
    buildHeapFromHash();
    printTopKPatterns(TOP_K);
    freeHashTable();
}

void mstMenu() {
    buildMST();
}

/**********************************************************
 * MAIN
 **********************************************************/
int main() {
    int choice;
    while (1) {
        printf("\n===== DNA Sequence Analyzer (C - DS Project) =====\n");
        printf("1. Add DNA Sequence\n");
        printf("2. List DNA Sequences\n");
        printf("3. Search Pattern in Sequence (KMP)\n");
        printf("4. Prefix Search using Trie\n");
        printf("5. k-mer Frequency + Top Patterns (Hash + Heap)\n");
        printf("6. Build DNA Similarity MST (Kruskal)\n");
        printf("7. Exit\n");
        printf("Enter choice: ");
        if (scanf("%d", &choice) != 1) {
            printf("Invalid input. Exiting.\n");
            break;
        }

        switch (choice) {
            case 1: addDNASequence(); break;
            case 2: listDNASequences(); break;
            case 3: patternSearchMenu(); break;
            case 4: trieMenu(); break;
            case 5: kmerMenu(); break;
            case 6: mstMenu(); break;
            case 7: printf("Exiting.\n"); return 0;
            default: printf("Invalid choice.\n"); break;
        }
    }
    return 0;
}
