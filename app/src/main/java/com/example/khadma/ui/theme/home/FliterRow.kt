import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items // Import the correct items function
import androidx.compose.runtime.Composable
import com.example.khadma.ui.theme.home.CategoryChip

@Composable
fun FilterRow() {
    LazyRow {
        // Use the items extension function that accepts a List
        items(items = listOf("All", "Popular", "Newest", "Top Rated")) { category ->
            CategoryChip(category)
        }
    }
}

