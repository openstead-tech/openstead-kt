import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable

@Serializable
data class Fixture(val id: Int, val marker: String)

suspend fun main() {
    val client = createSupabaseClient(
        checkNotNull(System.getenv("OPENSTEAD_URL")),
        checkNotNull(System.getenv("OPENSTEAD_PUBLISHABLE_KEY")),
    ) {
        install(Postgrest)
    }
    try {
        val rows = client.from("openstead_connect_sdk_probe")
            .select(Columns.list("id", "marker")) { limit(2) }
            .decodeList<Fixture>()
        check(rows == listOf(Fixture(27, "studio-sdk-isolated")))
        println("Kotlin SDK read the expected Openstead Studio fixture")
    } finally {
        client.close()
    }
}
