#include <assert.h>
#include "../web/wasm_adapter.c"

int main(void) {
    const char *out = analyze("ATATA", "ATA", 2, "ATATT");
    assert(strstr(out, "\"matches\":[0,2]"));
    assert(strstr(out, "\"reverse_complement\":\"TATAT\""));
    assert(strstr(out, "\"comparison_cost\":1"));
    assert(strstr(analyze("ACGT", "", 1, ""), "\"gc\":50.00"));
    assert(strstr(analyze("ACGT", "", 5, ""), "\"error\":"));
    return 0;
}
