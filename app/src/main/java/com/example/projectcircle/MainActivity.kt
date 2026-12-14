package com.example.projectcircle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectcircle.ui.theme.ProjectCircleTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuSeparator.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import java.io.IOException
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.first

val Context.dataStore by preferencesDataStore(name = "circle_preferences")
val GAMING_JOINED = booleanPreferencesKey("gaming_joined") // sets preference for string to allow bool vales instead of ("true" or "false")
val COLLEGE_FRIENDS_JOINED = booleanPreferencesKey("college_friends_joined")

suspend fun saveCircleMembership( // suspend can be paused and resumed later
    context: Context,
    isMember: Boolean,
    key: Preferences.Key<Boolean>
) {
    context.dataStore.edit { preferences ->
        preferences[key] = isMember // this writes true or false Bool
    }

}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ProjectCircleTheme {
                CircleScreen()
            }
        }
    }
}

data class Circle( // val is RO, var can be changed
    val name: String,
    var memberCount: Int = 0,
    val isPrivate: Boolean = false,
    val description: String? = null
)

@Composable
fun CircleScreen() {
    Column {
        Text(text = "Welcome to Circle!")

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Your communities, your people.")

        Spacer(modifier = Modifier.height(16.dp))

        val context = LocalContext.current

        val gaming = Circle(
            name = "Gaming",
            memberCount = 7,
            isPrivate = false,
            description = "Gaming with friends"
        )

        val collegeFriends = Circle(
            name = "College Friends",
            memberCount = 12,
            isPrivate = true,
            description = "For college friends"
        )

        val trips = Circle(
            name = "Trips",
            memberCount = 5,
            isPrivate = false,
            description = null
        )

        val circles = listOf(
            gaming,
            collegeFriends,
            trips
        )

        val coroutineScope = rememberCoroutineScope()

        var membership by rememberSaveable { // remembers keeps values during screen updates (recomp); Saveable restores values
            mutableStateOf(listOf(false, false, false))
        }

        LaunchedEffect(Unit) {
            val preferences = context.dataStore.data.first()

            val savedGamingMembership = preferences[GAMING_JOINED] ?: false // retrieves Gaming and becomes false is nothing was saved
            val savedCollegeMembership = preferences[COLLEGE_FRIENDS_JOINED] ?: false

            membership = membership.toMutableList().also {
                it[0] = savedGamingMembership
                it[1] = savedCollegeMembership
            }
        }

        var memberCounts by rememberSaveable {
            mutableStateOf(listOf(7, 12, 5))
        }

        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(circles) { index, circle ->
                println(index)
                println(circle.name)

                CircleCard(
                    circle = circle,
                    isMember = membership[index],
                    memberCount = memberCounts[index],
                    onJoin = {
                        membership = membership.toMutableList().also {
                            it[index] = true
                        }
                        memberCounts = memberCounts.toMutableList().also {
                            it[index] = it[index] + 1
                        }

                        val key = when (index) {
                            0 -> GAMING_JOINED
                            1 -> COLLEGE_FRIENDS_JOINED
                            else -> throw IllegalArgumentException("Unknown circle index: $index")
                        }

                        coroutineScope.launch {
                                saveCircleMembership(context, true, key)
                            }
                    },
                    onLeave = {
                        membership = membership.toMutableList().also {
                            it[index] = false
                        }

                        memberCounts = memberCounts.toMutableList().also {
                            it[index] = (it[index] - 1).coerceAtLeast(0)
                        }

                        val key = when (index) {
                            0 -> GAMING_JOINED
                            1 -> COLLEGE_FRIENDS_JOINED
                            else -> throw IllegalArgumentException("Unknown circle index: $index")
                        }

                        coroutineScope.launch {
                                saveCircleMembership(context, false, key)
                            }
                    }
                )
                    }
            }
        }
    }

@Composable
fun CircleCard(circle: Circle, isMember: Boolean, memberCount: Int, onJoin: () -> Unit, onLeave: () -> Unit) {
    Card (
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column (
            modifier = Modifier.padding(16.dp)
        ) {
            Row( // changing layout to a horizontal fix with member count
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(circle.name)
                Text("$memberCount members")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (circle.isPrivate) {
                        Icons.Filled.Lock
                    } else {
                        Icons.Filled.Public
                    },
                    contentDescription = null,

                    tint = if (circle.isPrivate) {
                        Color.Gray
                    } else {
                        Color(0xFF047A7E)
                    }
                )

                Text(
                    text = if (circle.isPrivate) {
                        "Private"
                    } else {
                        "Public"
                    }
                )
            }
            Text(text = circle.description ?: "No description")

            Button(
                onClick = {
                    if (!isMember) {
                        onJoin()
                    } else {
                        onLeave()
                    }
                }
            ) {
                Text(
                    if (isMember) {
                        "Leave Circle"
                    } else {
                        "Join Circle"
                    }
                )

            }
        }
    }
}