# Tutorial 6 - 2306165931
1. Test Plan adalah struktur utama atau wadah dari seluruh pengujian yang dilakukan di JMeter. Semua elemen seperti Thread Group, sampler, listener, dan configuration elements ditempatkan di dalam Test Plan.
Fungsi utama:
- Menentukan apa yang akan diuji, bagaimana cara pengujiannya, dan komponen apa saja yang digunakan.
- Menyimpan konfigurasi global seperti variabel, file input, dan pengaturan hasil uji.
- Dapat dianggap sebagai rencana lengkap simulasi pengujian performa.

Thread Group adalah komponen di dalam Test Plan yang berfungsi untuk mensimulasikan sejumlah pengguna (user) virtual yang akan mengakses aplikasi secara bersamaan.

Fungsi utama:
- Mengatur jumlah thread (user virtual) yang dijalankan.
- Menentukan ramp-up period (waktu jeda antara pengguna satu dengan lainnya saat mulai menjalankan uji).
- Menentukan jumlah loop (berapa kali tiap pengguna menjalankan skenario pengujian).

referensi: 
- https://www.geeksforgeeks.org/software-testing/thread-group-in-jmeter/
- https://www.browserstack.com/guide/jmeter-thread-group

2. Saya menambahkan header dengan name "content-type" dan value "application/json" pada HTTP Header Manager karena saya ingin memberitahu server bahwa data yang dikirim dalam permintaan (request) menggunakan format JSON.

Saya melalukan ini karena saya menguji endpoint API yang menerima data berbentuk JSON, misalnya pada metode POST atau PUT, agar server dapat memahami dan memproses isi request body dengan benar. Tanpa header ini, server bisa saja menganggap data yang dikirim bukan JSON (misalnya sebagai plain text atau form data), sehingga dapat menyebabkan error 400 (Bad Request) atau data tidak terbaca.

Dengan kata lain, saya menambahkan Content-Type: application/json supaya komunikasi antara JMeter dan server berjalan sesuai standar format data JSON, memastikan hasil pengujian akurat dan sesuai dengan perilaku aplikasi sebenarnya.

referensi:
- https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Content-Type
- https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Content-Type


3. JSON Extractor adalah Post-Processor di Apache JMeter yang digunakan untuk mengambil data (mengekstrak nilai) dari response body yang berbentuk JSON. Biasanya dipakai setelah melakukan HTTP Request yang mengembalikan JSON (misalnya API response).
Kegunaan JSON Extractor dalam Test Plan
- Mengambil data dari respons untuk digunakan di request selanjutnya.
- Contoh: Mengambil id dari respons POST api/create supaya bisa digunakan di GET /profile/{id} berikutnya.
- Mendukung pengujian berantai (chained tests).

    Jadi, hasil dari satu request bisa dipakai otomatis oleh request lain tanpa perlu input manual.

- Meningkatkan fleksibilitas test.

    Jika respons API berubah-ubah (misalnya ID dinamis), extractor memastikan test tetap berjalan.

- Menyimpan hasil ekstraksi dalam variabel JMeter.
    Misalnya hasil ekstraksi disimpan ke variabel ${idPost} → bisa digunakan di assertions atau di HTTP Request lain.

referensi:
- https://loadium.com/blog/how-to-use-json-extractor-in-jmeter
- https://www.blazemeter.com/blog/json-extractor


4. Assertions digunakan untuk memvalidasi hasil respons dari server agar sesuai dengan yang diharapkan. Jika assertion gagal berarti test gagal (ada error di API atau sistem). Dengan kata lain, Assertions memastikan data dan status yang diterima dari server benar. 3 contoh assertion:
- Response Assertion: memastikan teks tertentu muncul (atau tidak muncul) dalam respons. Contoh: Cek apakah respons mengandung "success": true, digunakan untuk memastikan API berhasil dijalankan.

- JSON Assertion Id
    - Assert JSON path exists → $.data.id
    - Expected value = ${idPost}
    - Centang Match as Regular Expression
    - Kegunaannya adalah memastikan data.id di respons ada, dan nilainya sama dengan variabel idPost yang diekstrak sebelumnya.
- JSON Assertion User Profile Id
    - Assert JSON path exists → $.data.userProfileId
    - Expected value = 8e417950-c0d1-416b-a019-e61f96324ba1
    - Kegunaannya adalah memastikan data.userProfileId benar-benar ada dan nilainya sesuai dengan yang diharapkan.

- Duration Assertion: Memastikan waktu respon server tidak melebihi batas tertentu. Contoh: Set maksimal waktu = 2000 ms, jika server membalas lebih dari 2 detik, test gagal.

referensi: 
- https://www.codekru.com/jmeter/json-assertion-in-jmeter
- https://www.geeksforgeeks.org/java/assertions-in-jmeter/
- https://jmeter.apache.org/usermanual/component_reference.html#Assertions


5. Number of Threads dalam JMeter menunjukkan jumlah pengguna virtual (virtual users) yang akan dijalankan secara bersamaan untuk melakukan pengujian beban. Setiap thread mewakili satu pengguna yang mengeksekusi seluruh skenario pengujian dari awal hingga akhir. Sementara itu, Ramp-up Period adalah waktu (dalam detik) yang dibutuhkan JMeter untuk menyalakan seluruh thread tersebut secara bertahap. Hubungan antara keduanya adalah bahwa ramp-up period menentukan seberapa cepat pengguna virtual akan aktif; semakin kecil nilai ramp-up dibanding jumlah thread, semakin cepat semua pengguna akan dijalankan dan semakin besar beban awal yang diterima server. Misalnya, jika terdapat 10 thread dengan ramp-up 20 detik, maka setiap 2 detik satu thread baru akan dijalankan hingga semuanya aktif. Dengan demikian, kombinasi kedua parameter ini mengatur intensitas serta kecepatan peningkatan beban dalam pengujian performa.

referensi:
- https://www.blazemeter.com/blog/jmeter-ramp-up-period
- https://apidog.com/ig/blog/jmeter-load-testing-5/


6. Hasil
- ![Git](src/main/resources/images/assertionresult.png)
- ![Git](src/main/resources/images/graph.png)
- ![Git](src/main/resources/images/resulttree.png)
- ![Git](src/main/resources/images/summaryreport.png)

Berdasarkan hasil Summary Report dan Graph Result, terlihat bahwa seluruh request yang dikirim oleh JMeter (baik Create Post, Get Post, maupun Update Post) memperoleh response code 200 dan 201, yang menandakan seluruh permintaan berhasil diproses oleh server tanpa error. Nilai waktu respons (response time) relatif rendah, berkisar antara 13 hingga 113 milidetik, menunjukkan performa sistem yang cukup efisien dalam menangani beban uji. Hal ini juga didukung oleh Graph Result yang stabil tanpa lonjakan waktu respons yang signifikan, sehingga dapat disimpulkan bahwa API masih mampu melayani permintaan dengan baik bahkan pada konfigurasi thread yang tinggi.

Sementara itu, hasil Assertion Result menunjukkan bahwa semua validasi terhadap JSON path seperti $.data.id dan $.data.userProfileId berhasil (semuanya failure=false dan error=false). Artinya, data yang diterima dari respons API sesuai dengan nilai yang diharapkan dan format JSON yang benar. Selain itu, View Result Tree juga memperlihatkan bahwa setiap permintaan yang dikirim menerima respons yang valid dengan ukuran payload sekitar 700 byte tanpa error. Secara keseluruhan, hasil ini menunjukkan bahwa API yang diuji memiliki stabilitas dan akurasi yang baik di bawah beban uji.

Pengujian dilakukan menggunakan perangkat laptop dengan spesifikasi AMD Ryzen 5 7530U with Radeon Graphics (2.00 GHz), RAM 16 GB (13,9 GB usable), dan sistem operasi Windows 11 64-bit. Berdasarkan hasil pemantauan melalui Java Monitoring & Management Console (JConsole), selama proses pengujian beban menggunakan JMeter, penggunaan CPU relatif stabil di kisaran 5–15%, sementara penggunaan memori heap meningkat secara bertahap dari sekitar 200 MB hingga 370 MB, menunjukkan bahwa aplikasi mampu menangani proses beban tanpa terjadi lonjakan penggunaan sumber daya yang ekstrem. Jumlah live threads yang aktif juga stabil di kisaran 219 thread, menandakan manajemen thread pada server berjalan dengan baik tanpa adanya thread leak. Dengan spesifikasi perangkat tersebut, sistem dinilai cukup optimal untuk menjalankan pengujian performa menggunakan JMeter, karena mampu menjaga kestabilan kinerja meskipun diuji dengan beban pengguna secara bersamaan.

referensi:
- https://docs.oracle.com/javase/8/docs/technotes/guides/management/jconsole.html
- https://stackoverflow.com/questions/47177/how-do-i-monitor-the-computers-cpu-memory-and-disk-usage-in-java




8. ![Git](src/main/resources/images/jconsole.png)
Berdasarkan hasil pemantauan melalui Java Monitoring & Management Console (JConsole) saat menjalankan Test Plan nomor 6, terlihat bahwa penggunaan Heap Memory mengalami fluktuasi yang cukup signifikan namun tetap berada dalam kisaran yang stabil, yaitu antara 200 MB hingga 370 MB. Pola naik-turun tersebut menunjukkan bahwa proses Garbage Collection (GC) bekerja dengan baik dalam mengelola alokasi dan dealokasi memori selama pengujian berlangsung. Tidak terdapat indikasi memory leak karena memori yang digunakan cenderung kembali menurun setelah mencapai puncak tertentu. Kondisi ini menandakan bahwa aplikasi mampu menangani beban dari JMeter secara efisien tanpa mengalami lonjakan memori yang berlebihan.

Sementara itu, grafik CPU Usage menunjukkan aktivitas yang cukup dinamis di awal pengujian, dengan penggunaan CPU berkisar antara 5–15%, kemudian menurun drastis hingga sekitar 0,4% menjelang akhir pengujian. Hal ini menandakan bahwa aktivitas utama proses uji beban terjadi di fase awal hingga pertengahan, sedangkan pada akhir pengujian beban sistem mulai berkurang. Grafik Threads memperlihatkan jumlah live threads yang stabil di kisaran 219–227, menandakan bahwa manajemen thread dalam aplikasi berjalan dengan baik tanpa adanya peningkatan jumlah thread secara tidak terkontrol. Sedangkan grafik Classes menunjukkan jumlah kelas yang dimuat tetap stabil di sekitar 17.000-an, yang berarti tidak ada class loading berlebihan selama proses berlangsung. Secara keseluruhan, hasil pengamatan ini menunjukkan bahwa sistem berjalan secara stabil, efisien, dan mampu menangani beban pengujian tanpa terjadi penurunan performa yang signifikan.

referensi:
- https://docs.oracle.com/javase/8/docs/technotes/guides/troubleshoot/tooldescr009.html
- https://docs.oracle.com/javase/8/docs/technotes/guides/management/jconsole.html


9. Performance testing adalah jenis pengujian perangkat lunak yang bertujuan untuk mengukur seberapa baik suatu aplikasi berfungsi di bawah beban kerja tertentu. Pengujian ini menilai aspek-aspek seperti kecepatan (response time), stabilitas, skalabilitas, dan penggunaan sumber daya sistem seperti CPU, memori, dan thread. Tujuannya adalah untuk memastikan bahwa aplikasi dapat menangani jumlah pengguna atau transaksi yang tinggi tanpa mengalami penurunan performa. Menurut Guru99 (2024) dan GeeksforGeeks (2023), performance testing sangat penting untuk menemukan bottleneck sistem sebelum aplikasi dirilis ke lingkungan produksi.

Dari hasil pengujian menggunakan JMeter dan JConsole, dapat disimpulkan bahwa aplikasi yang diuji memiliki performa yang cukup baik. Berdasarkan hasil summary report JMeter, seluruh request berhasil dengan status code 200 dan 201, menandakan tidak ada error dalam eksekusi. Hasil pemantauan JConsole juga menunjukkan bahwa penggunaan memori tetap stabil (sekitar 200–370 MB) dan CPU usage relatif rendah (maksimal ±15%), yang berarti aplikasi mampu menangani beban uji dengan efisien tanpa lonjakan konsumsi sumber daya. Selain itu, jumlah live threads dan loaded classes yang stabil menunjukkan bahwa sistem memiliki manajemen sumber daya yang baik dan tidak terjadi memory leak. Secara keseluruhan, kombinasi kedua alat ini memperlihatkan bahwa performa aplikasi sudah optimal untuk skala pengujian yang dilakukan.

referensi:
- https://www.testrail.com/blog/performance-testing-types/
- https://www.geeksforgeeks.org/software-testing/performance-testing-software-testing/
- https://www.guru99.com/performance-testing.html
- https://docs.oracle.com/javase/8/docs/technotes/guides/management/jconsole.html




10. Untuk meningkatkan performa hasil performance testing pada aplikasi, terdapat beberapa strategi optimasi yang dapat dilakukan. 
- Pertama, optimasi pada sisi server dan database dengan memastikan query efisien, penggunaan indexing yang tepat, serta caching data yang sering diakses untuk mengurangi waktu respon. 
- Kedua, pengoptimalan kode dan arsitektur aplikasi, seperti mengurangi kompleksitas logika bisnis, meminimalkan pemanggilan API yang berlebihan, serta menggunakan asynchronous processing atau load balancing agar beban dapat terbagi secara merata. 
- Ketiga, peningkatan efisiensi front-end dengan memperkecil ukuran file (misalnya melalui minifikasi JavaScript dan CSS), mengoptimalkan gambar, serta memanfaatkan Content Delivery Network (CDN) untuk mempercepat pengiriman konten ke pengguna. 

Dengan menerapkan kombinasi strategi tersebut, performa aplikasi dapat meningkat secara signifikan baik dari sisi waktu respon maupun kemampuan menangani beban tinggi.

referensi: 
- https://web.dev/learn/performance/why-speed-matters
- https://digitalskola.com/blog/data-engineer/apa-itu-performance-testing
