package com.example.mytestapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PeopleApp()
            }
        }
    }
}

enum class Screen {
    ADD, LIST, DELETE
}

data class Person(
    val id: Long? = null,
    val firstName: String,
    val lastName: String,
    val birthDate: String,
    val phone: String,
    val email: String,
    val address: String
)

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "people.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE people (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "firstName TEXT," +
                    "lastName TEXT," +
                    "birthDate TEXT," +
                    "phone TEXT," +
                    "email TEXT," +
                    "address TEXT" +
                    ")"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS people")
        onCreate(db)
    }

    fun insertPerson(person: Person): Long {
        val values = ContentValues().apply {
            put("firstName", person.firstName)
            put("lastName", person.lastName)
            put("birthDate", person.birthDate)
            put("phone", person.phone)
            put("email", person.email)
            put("address", person.address)
        }
        return writableDatabase.insert("people", null, values)
    }

    fun getAllPersons(): List<Person> {
        val list = mutableListOf<Person>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, firstName, lastName, birthDate, phone, email, address FROM people",
            null
        )
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getLong(0)
                    val firstName = cursor.getString(1) ?: ""
                    val lastName = cursor.getString(2) ?: ""
                    val birthDate = cursor.getString(3) ?: ""
                    val phone = cursor.getString(4) ?: ""
                    val email = cursor.getString(5) ?: ""
                    val address = cursor.getString(6) ?: ""
                    list.add(
                        Person(
                            id = id,
                            firstName = firstName,
                            lastName = lastName,
                            birthDate = birthDate,
                            phone = phone,
                            email = email,
                            address = address
                        )
                    )
                } while (cursor.moveToNext())
            }
        }
        return list
    }

    fun deletePerson(id: Long) {
        writableDatabase.delete("people", "id = ?", arrayOf(id.toString()))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleApp() {
    val context = LocalContext.current
    val dbHelper = remember { DBHelper(context) }
    var currentScreen by remember { mutableStateOf(Screen.ADD) }
    var people by remember { mutableStateOf(dbHelper.getAllPersons()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dane osobowe") },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(
                current = currentScreen,
                onSelect = { currentScreen = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            MainButtonsRow(
                onSelect = { currentScreen = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (currentScreen) {
                Screen.ADD -> AddPersonScreen(
                    onAdd = { p ->
                        dbHelper.insertPerson(p)
                        people = dbHelper.getAllPersons()
                    }
                )

                Screen.LIST -> ListPersonsScreen(people)

                Screen.DELETE -> DeletePersonScreen(
                    people = people,
                    onDelete = { person ->
                        person.id?.let { dbHelper.deletePerson(it) }
                        people = dbHelper.getAllPersons()
                    }
                )
            }
        }
    }
}

@Composable
fun MainButtonsRow(
    onSelect: (Screen) -> Unit
) {
    Column {
        Text(
            text = "Ekran główny",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = { onSelect(Screen.ADD) }
            ) {
                Text("Dodaj osobę")
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { onSelect(Screen.LIST) }
            ) {
                Text("Lista danych")
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { onSelect(Screen.DELETE) }
            ) {
                Text("Usuń osobę")
            }
        }
    }
}

@Composable
fun BottomNavBar(
    current: Screen,
    onSelect: (Screen) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = current == Screen.ADD,
            onClick = { onSelect(Screen.ADD) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Add") },
            label = { Text("Dodaj") }
        )
        NavigationBarItem(
            selected = current == Screen.LIST,
            onClick = { onSelect(Screen.LIST) },
            icon = { Icon(Icons.Default.List, contentDescription = "List") },
            label = { Text("Lista") }
        )
        NavigationBarItem(
            selected = current == Screen.DELETE,
            onClick = { onSelect(Screen.DELETE) },
            icon = { Icon(Icons.Default.Delete, contentDescription = "Delete") },
            label = { Text("Usuń") }
        )
    }
}

@Composable
fun AddPersonScreen(
    onAdd: (Person) -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var successText by remember { mutableStateOf<String?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Dodaj osobę",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("Imię") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Nazwisko") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = birthDate,
            onValueChange = { birthDate = it },
            label = { Text("Data urodzenia (np. 2000-01-01)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Numer telefonu") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Adres") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (firstName.isBlank() || lastName.isBlank()) {
                    errorText = "Imię i nazwisko są wymagane."
                    successText = null
                } else {
                    onAdd(
                        Person(
                            firstName = firstName.trim(),
                            lastName = lastName.trim(),
                            birthDate = birthDate.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            address = address.trim()
                        )
                    )
                    errorText = null
                    successText = "Osoba została dodana."
                    firstName = ""
                    lastName = ""
                    birthDate = ""
                    phone = ""
                    email = ""
                    address = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Zapisz osobę")
        }

        errorText?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        successText?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ListPersonsScreen(people: List<Person>) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Lista osób",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (people.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Brak zapisanych osób.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(people) { person ->
                    PersonCard(person = person, showDeleteButton = false, onDelete = {})
                }
            }
        }
    }
}

@Composable
fun DeletePersonScreen(
    people: List<Person>,
    onDelete: (Person) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Usuń osobę",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (people.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Brak osób do usunięcia.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(people) { person ->
                    PersonCard(
                        person = person,
                        showDeleteButton = true,
                        onDelete = { onDelete(person) }
                    )
                }
            }
        }
    }
}

@Composable
fun PersonCard(
    person: Person,
    showDeleteButton: Boolean,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Text(
                "${person.firstName} ${person.lastName}",
                style = MaterialTheme.typography.titleMedium
            )
            if (person.birthDate.isNotBlank()) {
                Text("Data urodzenia: ${person.birthDate}")
            }
            if (person.phone.isNotBlank()) {
                Text("Telefon: ${person.phone}")
            }
            if (person.email.isNotBlank()) {
                Text("E-mail: ${person.email}")
            }
            if (person.address.isNotBlank()) {
                Text("Adres: ${person.address}")
            }

            if (showDeleteButton) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete"
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Usuń")
                }
            }
        }
    }
}
