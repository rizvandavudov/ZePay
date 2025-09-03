package com.example.zepay.ui.HelpScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

@Composable
fun AboutScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        // Top bar: Back + Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Geri"
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "\uD83D\uDCF1 ZE-PAY  HAQQINDA",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = """
                
                ZE-PAY  HAQQINDA
                
                ZePay – gündəlik maliyyə idarəçiliyiniz üçün sadə, sürətli və etibarlı həll.
                

                Məqsədimiz – mikro və kiçik sahibkarların, fərdi satıcıların və ticarət fəaliyyəti ilə məşğul olan şəxslərin gündəlik gəlir və xərclərini rahatlıqla izləməsini təmin etməkdir.

                Siz artıq kağızda qeyd aparmağa, unudulmuş xərcləri axtarmağa və hesabatlarla vaxt itirməyə son verirsiniz.

                ZePay ilə edə biləcəkləriniz:
                • Günlük alınan və göndərilən pulları qeyd edin
                • Mal və məhsul gəlirlərini izləyin
                • İlkin balansları təyin edin
                • Gün sonu nəticəni avtomatik hesablayın
                • Sadə və intuitiv interfeyslə istifadə edin

                Tətbiq xüsusiyyətləri:
                ✅ Offline işləyir
                ✅ Minimalist və gözoxşayan dizayn
                ✅ Lokal dil dəstəyi – Azərbaycan dilində hazırlanıb

                Biz istifadəçinin rahatlığını və məlumatlarının təhlükəsizliyini ön planda tuturuq. ZePay daim yenilənir və təkmilləşdirilir – Sizdən gələn rəy və təkliflər bu inkişafın ayrılmaz hissəsidir.

                ZePay – Sizin cibinizdə şəxsi mühasibiniz.

                Versiya: 1.0.0
            """.trimIndent(),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Color.DarkGray,
            textAlign = TextAlign.Justify
        )
    }
}
