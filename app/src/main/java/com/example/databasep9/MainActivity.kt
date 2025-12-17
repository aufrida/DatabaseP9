package com.example.databasep9

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import android.widget.Button
import android.widget.EditText

class MainActivity : AppCompatActivity() {

    private lateinit var edtNim: EditText
    private lateinit var edtNama: EditText
    private lateinit var btnSimpan: Button
    private lateinit var recyclerView: RecyclerView

    private lateinit var db: AppDatabase
    private lateinit var adapter: StudentAdapter

    private var selectedStudent: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        edtNim = findViewById(R.id.edtNim)
        edtNama = findViewById(R.id.edtNama)
        btnSimpan = findViewById(R.id.btnSimpan)
        recyclerView = findViewById(R.id.recyclerView)

        db = AppDatabase.getInstance(this)

        adapter = StudentAdapter(
            onEdit = { student ->
                edtNim.setText(student.nim)
                edtNama.setText(student.nama)
                selectedStudent = student
                btnSimpan.text = "Update"
            },
            onDelete = { student ->
                lifecycleScope.launch {
                    db.studentDao().delete(student)
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            db.studentDao().getAll().collectLatest {
                adapter.submitList(it)
            }
        }

        btnSimpan.setOnClickListener {
            val nim = edtNim.text.toString()
            val nama = edtNama.text.toString()

            if (nim.isEmpty() || nama.isEmpty()) return@setOnClickListener

            lifecycleScope.launch {
                if (selectedStudent == null) {
                    db.studentDao().insert(Student(nim = nim, nama = nama))
                } else {
                    db.studentDao().update(
                        selectedStudent!!.copy(nim = nim, nama = nama)
                    )
                    selectedStudent = null
                    btnSimpan.text = "Simpan"
                }
            }

            edtNim.text.clear()
            edtNama.text.clear()
        }
    }
}