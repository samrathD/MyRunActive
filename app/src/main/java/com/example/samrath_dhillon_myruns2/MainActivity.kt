package com.example.samrath_dhillon_myruns2

import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.example.samrath_dhillon_myruns2.History.HistoryFragment
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabase
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabaseDao
import com.example.samrath_dhillon_myruns2.Repository.ExerciseEntryRepository
import com.example.samrath_dhillon_myruns2.Settings.SettingsFragment
import com.example.samrath_dhillon_myruns2.Start.StartFragment
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.tabs.TabLayoutMediator.TabConfigurationStrategy
class MainActivity : AppCompatActivity() {
    private lateinit var startFragment: Fragment
    private lateinit var historyFragment: Fragment
    private lateinit var settingsFragment: Fragment
    private lateinit var viewPager2: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var fragments: ArrayList<Fragment>
    private lateinit var fragmentAdapter: MyFragmentStateAdapter
    private lateinit var tabConfigurationStrategy: TabConfigurationStrategy
    private lateinit var tabLayoutMediator: TabLayoutMediator
    private val tabTitles = arrayOf("Start", "History", "Settings")

    private lateinit var database: ExerciseEntryDatabase
    private lateinit var exerciseEntryDatabaseDao: ExerciseEntryDatabaseDao
    private lateinit var exerciseEntryRepository: ExerciseEntryRepository
    lateinit var exerciseEntryFactory: ExerciseEntryViewModelFactory
    private lateinit var exerciseEntryViewModel: ExerciseEntryViewModel

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

//        Permissions
        Util.checkPermissions(this)

//        Views
        viewPager2 = findViewById(R.id.viewPager2)
        tabLayout = findViewById(R.id.tab)

//        Database
//        database = ExerciseEntryDatabase.getInstance(this)
//        exerciseEntryDatabaseDao = database.exerciseEntryDatabaseDao
//        exerciseEntryRepository = ExerciseEntryRepository(exerciseEntryDatabaseDao)
//        exerciseEntryFactory = ExerciseEntryViewModelFactory(exerciseEntryRepository)
//        exerciseEntryViewModel = ViewModelProvider(this,exerciseEntryFactory).get(ExerciseEntryViewModel::class.java)



//        Frgments
        startFragment = StartFragment()
        historyFragment = HistoryFragment()
        settingsFragment = SettingsFragment()
        fragments = ArrayList()

        fragments.add(startFragment)
        fragments.add(historyFragment)
        fragments.add(settingsFragment)

        fragmentAdapter = MyFragmentStateAdapter(this,fragments)
        viewPager2.adapter = fragmentAdapter

        tabConfigurationStrategy = TabConfigurationStrategy(){
                tab: TabLayout.Tab, position: Int ->
            tab.text = tabTitles[position]
        }
        tabLayoutMediator = TabLayoutMediator(tabLayout,viewPager2,tabConfigurationStrategy)
        tabLayoutMediator.attach()
    }

    override fun onDestroy() {
        super.onDestroy()
        tabLayoutMediator.detach()
    }
}