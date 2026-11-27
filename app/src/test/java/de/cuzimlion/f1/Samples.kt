package de.cuzimlion.f1

/** Kleine Beispiel-Daten im Format der echten Quellen. */
object Samples {
    const val RS = '\u001e'

    val schedule = """
    {"MRData":{"RaceTable":{"season":"2026","Races":[
      {"season":"2026","round":"22","raceName":"Qatar Grand Prix","date":"2026-11-29","time":"16:00:00Z",
       "Circuit":{"circuitName":"Lusail International Circuit","Location":{"locality":"Lusail","country":"Qatar"}},
       "FirstPractice":{"date":"2026-11-27","time":"13:30:00Z"},
       "SprintQualifying":{"date":"2026-11-27","time":"17:30:00Z"},
       "Sprint":{"date":"2026-11-28","time":"14:00:00Z"},
       "Qualifying":{"date":"2026-11-28","time":"18:00:00Z"}},
      {"season":"2026","round":"23","raceName":"Abu Dhabi Grand Prix","date":"2026-12-06","time":"13:00:00Z",
       "Circuit":{"circuitName":"Yas Marina Circuit","Location":{"locality":"Abu Dhabi","country":"UAE"}},
       "FirstPractice":{"date":"2026-12-04","time":"09:30:00Z"},
       "SecondPractice":{"date":"2026-12-04","time":"13:00:00Z"},
       "ThirdPractice":{"date":"2026-12-05","time":"10:30:00Z"},
       "Qualifying":{"date":"2026-12-05","time":"14:00:00Z"}}
    ]}}}
    """.trimIndent()

    val drivers = """
    {"MRData":{"StandingsTable":{"StandingsLists":[{"DriverStandings":[
      {"position":"1","points":"390","wins":"7","Driver":{"permanentNumber":"4","code":"NOR","givenName":"Lando","familyName":"Norris"},"Constructors":[{"constructorId":"mclaren","name":"McLaren"}]},
      {"position":"2","points":"366.5","wins":"6","Driver":{"permanentNumber":"81","code":"PIA","givenName":"Oscar","familyName":"Piastri"},"Constructors":[{"constructorId":"mclaren","name":"McLaren"}]}
    ]}]}}}
    """.trimIndent()

    val raceResults = """
    {"MRData":{"RaceTable":{"Races":[{"season":"2026","round":"21","raceName":"Las Vegas Grand Prix","date":"2026-11-21","time":"04:00:00Z",
      "Circuit":{"circuitName":"Las Vegas Strip Circuit","Location":{"locality":"Las Vegas","country":"USA"}},
      "Results":[
        {"number":"1","position":"1","points":"25","grid":"2","status":"Finished","Time":{"time":"1:21:08.429"},
         "Driver":{"code":"VER","givenName":"Max","familyName":"Verstappen"},"Constructor":{"constructorId":"red_bull","name":"Red Bull"},
         "FastestLap":{"rank":"1"}},
        {"number":"63","position":"2","points":"18","grid":"1","status":"Finished","Time":{"time":"+3.417"},
         "Driver":{"code":"RUS","givenName":"George","familyName":"Russell"},"Constructor":{"constructorId":"mercedes","name":"Mercedes"}},
        {"number":"44","position":"3","points":"15","grid":"5","status":"Lapped",
         "Driver":{"code":"HAM","givenName":"Lewis","familyName":"Hamilton"},"Constructor":{"constructorId":"ferrari","name":"Ferrari"}}
      ]}]}}}
    """.trimIndent()

    val quali = """
    {"MRData":{"RaceTable":{"Races":[{"season":"2026","round":"21","raceName":"Las Vegas Grand Prix","date":"2026-11-21",
      "QualifyingResults":[
        {"number":"63","position":"1","Q1":"1:33.1","Q2":"1:32.8","Q3":"1:32.31",
         "Driver":{"code":"RUS","givenName":"George","familyName":"Russell"},"Constructor":{"constructorId":"mercedes","name":"Mercedes"}},
        {"number":"18","position":"16","Q1":"1:34.0",
         "Driver":{"code":"STR","givenName":"Lance","familyName":"Stroll"},"Constructor":{"constructorId":"aston_martin","name":"Aston Martin"}}
      ]}]}}}
    """.trimIndent()

    val rss = """
    <?xml version="1.0" encoding="UTF-8"?>
    <rss version="2.0" xmlns:dc="http://purl.org/dc/elements/1.1/"><channel><title>F1</title>
      <item><title>Norris holt Pole in Katar</title><link>https://example.com/a</link>
        <description><![CDATA[<p>Der Brite war <b>schnell</b> &amp; fehlerfrei.</p>]]></description>
        <pubDate>Fri, 27 Nov 2026 18:30:00 +0100</pubDate>
        <enclosure url="https://example.com/a.jpg" type="image/jpeg" length="1"/></item>
      <item><title>Ohne Datum</title><link>https://example.com/b</link><description>Text</description></item>
    </channel></rss>
    """.trimIndent()

    /** Antwort auf „Subscribe“ (Typ 3) mit Startzustand. */
    val subscribeResult = """
    {"type":3,"invocationId":"0","result":{
      "SessionInfo":{"Meeting":{"Name":"Qatar Grand Prix"},"Name":"Race","Type":"Race"},
      "SessionStatus":{"Status":"Started"},
      "TrackStatus":{"Status":"1","Message":"AllClear"},
      "LapCount":{"CurrentLap":12,"TotalLaps":57},
      "WeatherData":{"AirTemp":"24.1","TrackTemp":"29.8","Rainfall":"0"},
      "DriverList":{
        "1":{"RacingNumber":"1","Tla":"VER","FirstName":"Max","LastName":"Verstappen","TeamName":"Red Bull Racing","TeamColour":"3671C6","Line":2},
        "4":{"RacingNumber":"4","Tla":"NOR","FirstName":"Lando","LastName":"Norris","TeamName":"McLaren","TeamColour":"FF8000","Line":1},
        "16":{"RacingNumber":"16","Tla":"LEC","FirstName":"Charles","LastName":"Leclerc","TeamName":"Ferrari","TeamColour":"E8002D","Line":3},
        "44":{"RacingNumber":"44","Tla":"HAM","FirstName":"Lewis","LastName":"Hamilton","TeamName":"Ferrari","TeamColour":"E8002D","Line":4}
      },
      "TimingData":{"Lines":{
        "4":{"Position":"1","GapToLeader":"LAP 12","IntervalToPositionAhead":{"Value":"LAP 12"},"LastLapTime":{"Value":"1:24.101"},"BestLapTime":{"Value":"1:23.980"},"NumberOfLaps":12},
        "1":{"Position":"2","GapToLeader":"+1.204","IntervalToPositionAhead":{"Value":"+1.204"},"LastLapTime":{"Value":"1:24.300"},"NumberOfLaps":12},
        "16":{"Position":"3","GapToLeader":"+4.880","IntervalToPositionAhead":{"Value":"+3.676"},"LastLapTime":{"Value":"1:24.512"},"NumberOfLaps":12},
        "44":{"Position":"4","GapToLeader":"+9.100","IntervalToPositionAhead":{"Value":"+4.220"},"InPit":true,"NumberOfLaps":11}
      }},
      "TimingAppData":{"Lines":{
        "4":{"Stints":[{"Compound":"MEDIUM","TotalLaps":12}]},
        "1":{"Stints":[{"Compound":"MEDIUM","TotalLaps":12}]},
        "16":{"Stints":[{"Compound":"HARD","TotalLaps":12}]},
        "44":{"Stints":[{"Compound":"SOFT","TotalLaps":11}]}
      }},
      "RaceControlMessages":{"Messages":[{"Utc":"2026-11-29T16:03:00","Lap":1,"Category":"Flag","Flag":"GREEN","Message":"GREEN LIGHT - PIT EXIT OPEN"}]}
    }}
    """.trimIndent()

    /** Teil-Updates wie im echten Feed. */
    val updates = listOf(
        """{"type":1,"target":"feed","arguments":["TimingData",{"Lines":{"1":{"Position":"1","GapToLeader":"LAP 13","IntervalToPositionAhead":{"Value":"LAP 13"}},"4":{"Position":"2","GapToLeader":"+0.512","IntervalToPositionAhead":{"Value":"+0.512"}}}},"2026-11-29T16:20:00Z"]}""",
        """{"type":1,"target":"feed","arguments":["TimingAppData",{"Lines":{"44":{"Stints":{"1":{"Compound":"HARD","TotalLaps":0}}}}},"2026-11-29T16:20:01Z"]}""",
        """{"type":1,"target":"feed","arguments":["LapCount",{"CurrentLap":13},"2026-11-29T16:20:02Z"]}""",
        """{"type":1,"target":"feed","arguments":["TrackStatus",{"Status":"4","Message":"SCDeployed"},"2026-11-29T16:20:03Z"]}""",
        """{"type":1,"target":"feed","arguments":["RaceControlMessages",{"Messages":{"1":{"Utc":"2026-11-29T16:20:03","Lap":13,"Category":"SafetyCar","Status":"DEPLOYED","Message":"SAFETY CAR DEPLOYED"}}},"2026-11-29T16:20:03Z"]}""",
        """{"type":1,"target":"feed","arguments":["Position.z","7ZBBCsIwEEX3OUf","2026-11-29T16:20:04Z"]}""",
        """{"type":6}""",
    )
}
