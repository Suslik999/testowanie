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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

/** ====== i18n (PL/EN) inside one file ====== */
enum class AppLang { PL, EN }

data class Strings(
    val appTitle: String,
    val back: String,

    val languageLabel: String,
    val toEnglish: String,
    val toPolish: String,

    val mainScreen: String,
    val addPersonBtn: String,
    val listDataBtn: String,
    val deletePersonBtn: String,

    val tabAdd: String,
    val tabList: String,
    val tabDelete: String,

    val addTitle: String,
    val firstName: String,
    val lastName: String,
    val birthDate: String,
    val phone: String,
    val email: String,
    val address: String,
    val savePerson: String,
    val nameRequired: String,
    val addedOk: String,

    val listTitle: String,
    val emptyList: String,

    val deleteTitle: String,
    val emptyDelete: String,
    val delete: String,

    val bornLabel: String,
    val phoneLabel: String,
    val emailLabel: String,
    val addressLabel: String,

    val confirmDeleteTitle: String,
    val confirmDeleteMsg: String,
    val cancel: String,
    val confirm: String
)

private fun strings(lang: AppLang): Strings = when (lang) {
    AppLang.PL -> Strings(
        appTitle = "Dane osobowe",
        back = "Wstecz",

        languageLabel = "Język",
        toEnglish = "English",
        toPolish = "Polski",

        mainScreen = "Ekran główny",
        addPersonBtn = "Dodaj osobę",
        listDataBtn = "Lista danych",
        deletePersonBtn = "Usuń osobę",

        tabAdd = "Dodaj",
        tabList = "Lista",
        tabDelete = "Usuń",

        addTitle = "Dodaj osobę",
        firstName = "Imię",
        lastName = "Nazwisko",
        birthDate = "Data urodzenia (np. 2000-01-01)",
        phone = "Numer telefonu",
        email = "E-mail",
        address = "Adres",
        savePerson = "Zapisz osobę",
        nameRequired = "Imię i nazwisko są wymagane.",
        addedOk = "Osoba została dodana.",

        listTitle = "Lista osób",
        emptyList = "Brak zapisanych osób.",

        deleteTitle = "Usuń osobę",
        emptyDelete = "Brak osób do usunięcia.",
        delete = "Usuń",

        bornLabel = "Data urodzenia",
        phoneLabel = "Telefon",
        emailLabel = "E-mail",
        addressLabel = "Adres",

        confirmDeleteTitle = "Usunąć osobę?",
        confirmDeleteMsg = "Tej operacji nie można cofnąć.",
        cancel = "Anuluj",
        confirm = "Usuń"
    )

    AppLang.EN -> Strings(
        appTitle = "Personal data",
        back = "Back",

        languageLabel = "Language",
        toEnglish = "English",
        toPolish = "Polish",

        mainScreen = "Home screen",
        addPersonBtn = "Add person",
        listDataBtn = "Data list",
        deletePersonBtn = "Delete person",

        tabAdd = "Add",
        tabList = "List",
        tabDelete = "Delete",

        addTitle = "Add person",
        firstName = "First name",
        lastName = "Last name",
        birthDate = "Birth date (e.g. 2000-01-01)",
        phone = "Phone number",
        email = "E-mail",
        address = "Address",
        savePerson = "Save person",
        nameRequired = "First name and last name are required.",
        addedOk = "Person has been added.",

        listTitle = "People list",
        emptyList = "No saved people.",

        deleteTitle = "Delete person",
        emptyDelete = "No people to delete.",
        delete = "Delete",

        bornLabel = "Birth date",
        phoneLabel = "Phone",
        emailLabel = "E-mail",
        addressLabel = "Address",

        confirmDeleteTitle = "Delete this person?",
        confirmDeleteMsg = "This action cannot be undone.",
        cancel = "Cancel",
        confirm = "Delete"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleApp() {
    val context = LocalContext.current
    val dbHelper = remember { DBHelper(context) }

    var lang by remember { mutableStateOf(AppLang.PL) }
    val t = remember(lang) { strings(lang) }

    var currentScreen by remember { mutableStateOf(Screen.ADD) }
    var people by remember { mutableStateOf(dbHelper.getAllPersons()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(t.appTitle) },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = t.back
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(
                current = currentScreen,
                onSelect = { currentScreen = it },
                t = t
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Language toggle button (PL <-> EN)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { lang = if (lang == AppLang.PL) AppLang.EN else AppLang.PL }
                ) {
                    val target = if (lang == AppLang.PL) t.toEnglish else t.toPolish
                    Text("${t.languageLabel}: $target")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            MainButtonsRow(
                onSelect = { currentScreen = it },
                t = t
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (currentScreen) {
                Screen.ADD -> AddPersonScreen(
                    onAdd = { p ->
                        dbHelper.insertPerson(p)
                        people = dbHelper.getAllPersons()
                    },
                    t = t
                )

                Screen.LIST -> ListPersonsScreen(people, t)

                Screen.DELETE -> DeletePersonScreen(
                    people = people,
                    onDeleteConfirmed = { person ->
                        person.id?.let { dbHelper.deletePerson(it) }
                        people = dbHelper.getAllPersons()
                    },
                    t = t
                )
            }
        }
    }
}

@Composable
fun MainButtonsRow(
    onSelect: (Screen) -> Unit,
    t: Strings
) {
    Column {
        Text(
            text = t.mainScreen,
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
                Text(t.addPersonBtn)
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { onSelect(Screen.LIST) }
            ) {
                Text(t.listDataBtn)
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { onSelect(Screen.DELETE) }
            ) {
                Text(t.deletePersonBtn)
            }
        }
    }
}

@Composable
fun BottomNavBar(
    current: Screen,
    onSelect: (Screen) -> Unit,
    t: Strings
) {
    NavigationBar {
        NavigationBarItem(
            selected = current == Screen.ADD,
            onClick = { onSelect(Screen.ADD) },
            icon = { Icon(Icons.Default.Person, contentDescription = t.tabAdd) },
            label = { Text(t.tabAdd) }
        )
        NavigationBarItem(
            selected = current == Screen.LIST,
            onClick = { onSelect(Screen.LIST) },
            icon = { Icon(Icons.Default.List, contentDescription = t.tabList) },
            label = { Text(t.tabList) }
        )
        NavigationBarItem(
            selected = current == Screen.DELETE,
            onClick = { onSelect(Screen.DELETE) },
            icon = { Icon(Icons.Default.Delete, contentDescription = t.tabDelete) },
            label = { Text(t.tabDelete) }
        )
    }
}

@Composable
fun AddPersonScreen(
    onAdd: (Person) -> Unit,
    t: Strings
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
            text = t.addTitle,
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text(t.firstName) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text(t.lastName) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = birthDate,
            onValueChange = { birthDate = it },
            label = { Text(t.birthDate) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(t.phone) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(t.email) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text(t.address) },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (firstName.isBlank() || lastName.isBlank()) {
                    errorText = t.nameRequired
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
                    successText = t.addedOk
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
            Text(t.savePerson)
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
fun ListPersonsScreen(people: List<Person>, t: Strings) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = t.listTitle,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (people.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(t.emptyList)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(people) { person ->
                    PersonCard(person = person, showDeleteButton = false, onDelete = {}, t = t)
                }
            }
        }
    }
}

@Composable
fun DeletePersonScreen(
    people: List<Person>,
    onDeleteConfirmed: (Person) -> Unit,
    t: Strings
) {
    var pendingDelete by remember { mutableStateOf<Person?>(null) }

    // Confirmation dialog
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(t.confirmDeleteTitle) },
            text = { Text(t.confirmDeleteMsg) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val person = pendingDelete
                        pendingDelete = null
                        if (person != null) onDeleteConfirmed(person)
                    }
                ) { Text(t.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(t.cancel)
                }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = t.deleteTitle,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (people.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(t.emptyDelete)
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
                        onDelete = { pendingDelete = person },
                        t = t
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
    onDelete: () -> Unit,
    t: Strings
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
                Text("${t.bornLabel}: ${person.birthDate}")
            }
            if (person.phone.isNotBlank()) {
                Text("${t.phoneLabel}: ${person.phone}")
            }
            if (person.email.isNotBlank()) {
                Text("${t.emailLabel}: ${person.email}")
            }
            if (person.address.isNotBlank()) {
                Text("${t.addressLabel}: ${person.address}")
            }

            if (showDeleteButton) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = t.delete
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(t.delete)
                }
            }
        }
    }
}
