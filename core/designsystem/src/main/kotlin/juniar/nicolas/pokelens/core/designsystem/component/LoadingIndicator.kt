package juniar.nicolas.pokelens.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import juniar.nicolas.pokelens.core.designsystem.R
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@Composable
fun LoadingIndicator(
    message: String = stringResource(R.string.ds_loading),
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(Spacing.xl),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(Spacing.xl))
        Spacer(modifier = Modifier.width(Spacing.md))
        Text(text = message, style = MaterialTheme.typography.bodyMedium)
    }
}
