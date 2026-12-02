# AI Usage Statement
# *AI Statements for other portions of this project are available in their sections*
#
# AI was used to generate the routes for GET /records and POST /records. I was already familiar
# with the concept of routes and middleware from development with React, but I wasn't sure about
# the specific format of Python and FastAPI. These first two functions let me get a basic understanding
# of how to write the route itself, as I understood the SQL well. They helped me understand how to read in
# parameters using Body() and the types of exceptions, for example
# I exclusively used ChatGPT (GPT-6) for development with FastAPI
#
# Immediately after the AI generated those two routes, I asked it the best way to test the routes, and
# it walked me through how to use FastAPI in the browser to test my routes and verify the database changes. It 
# also told me how to read the different error codes. After testing the routes to verify they worked, I
# tried to implement the remaining record-related routes. This went well, though AI had to help me validate
# the arguments in some cases.
#
# The song-related routes carry a lot more complexity, though I knew roughly what they required. ChatGPT introduced
# me to concepts such as "SELECT 1" and "FOR UPDATE". For these routes, I would implement a route I thought
# could work, or wrote in pseudocode in places where I wasn't confident. ChatGPT filled in the blanks and
# added error-checking and error-proofing, such as when one query looked at an unrelated table, it used FOR 
# UPDATE to prevent a race condition. This would've been hard for me to find by myself.
#
# Some routes, such as swap and move_song, did require more extensive AI assistance. However, I always read through
# the code to look at the process and check for errors, and I used FastAPI's browser interface (as well as the app itself)
# to test the routes.
# The last route implemented, the route for retrieving report information, was implemented almost entirely myself. I had ChatGPT
# assist me with efficiently checking null fields, and it suggested type checking, but the SQL, input validation, sorting logic,
# and return statement were entirely my work
#
# ChatGPT also helped me diagnose errors that would've been hard to pinpoint myself. Most prominently, one of
# my new endpoints was repeatedly giving error code 422, even after slight tweaks. ChatGPT quickly suspected that
# it could be a route url conflict, and indeed it was. This saved me a considerable amount of time.
#
# AI assistance was not a necessity for developing these routes, but it saved me a large amount of time overall and gave me
# confidence that my code was correct, since it acted as someone to check my work.
# For development up to CS 348 Project Phase 2, I estimate the FastAPI backend (and its associated difficulties)
# took 5-6 hours to finish

import os
import psycopg

from uuid import UUID, uuid4
from dotenv import load_dotenv
from psycopg.rows import dict_row
from psycopg.errors import UniqueViolation, ForeignKeyViolation, CheckViolation
from fastapi import FastAPI, HTTPException, Body
from datetime import datetime, timezone

app = FastAPI()
load_dotenv()

DATABASE_URL = os.environ["DATABASE_URL"]
MY_USER_ID = os.environ["MY_USER_ID"]

# Exchanges the names and playlists of two records
@app.post("/records/swap")
def swap_playlists(
    first_record_id: UUID = Body(),
    second_record_id: UUID = Body()
):
    if first_record_id == second_record_id:
        raise HTTPException(
            status_code=400,
            detail="You must select two different records."
        )

    try:
        with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
            with conn.cursor() as cursor:

                cursor.execute(
                    """
                    SELECT record_id, name
                    FROM public."Records"
                    WHERE record_id IN (%s, %s)
                        AND owner_uid = %s
                    ORDER BY record_id
                    FOR UPDATE;
                    """,
                    (first_record_id, second_record_id, MY_USER_ID)
                )

                records = {
                    row["record_id"]: row["name"]
                    for row in cursor.fetchall()
                }

                if len(records) != 2:
                    raise HTTPException(
                        status_code=404,
                        detail="One or both records were not found."
                    )

                first_name = records[first_record_id]
                second_name = records[second_record_id]

                cursor.execute(
                    """
                    SELECT record_id, track_id, playlist_position
                    FROM public."RecordSongs"
                    WHERE record_id IN (%s, %s)
                    ORDER BY record_id, playlist_position;
                    """,
                    (first_record_id, second_record_id)
                )

                first_songs = []
                second_songs = []

                for song in cursor.fetchall():
                    entry = (
                        song["track_id"],
                        song["playlist_position"]
                    )

                    if song["record_id"] == first_record_id:
                        first_songs.append(entry)
                    else:
                        second_songs.append(entry)

                cursor.execute(
                    """
                    DELETE FROM public."RecordSongs"
                    WHERE record_id IN (%s, %s);
                    """,
                    (first_record_id, second_record_id)
                )

                for track_id, position in second_songs:
                    cursor.execute(
                        """
                        INSERT INTO public."RecordSongs"
                            (record_id, track_id, playlist_position)
                        VALUES (%s, %s, %s);
                        """,
                        (first_record_id, track_id, position)
                    )

                for track_id, position in first_songs:
                    cursor.execute(
                        """
                        INSERT INTO public."RecordSongs"
                            (record_id, track_id, playlist_position)
                        VALUES (%s, %s, %s);
                        """,
                        (second_record_id, track_id, position)
                    )

                temporary_name = f"__swap_{uuid4().hex}"

                cursor.execute(
                    """
                    UPDATE public."Records"
                    SET name = %s
                    WHERE record_id = %s;
                    """,
                    (temporary_name, first_record_id)
                )

                cursor.execute(
                    """
                    UPDATE public."Records"
                    SET name = %s
                    WHERE record_id = %s;
                    """,
                    (first_name, second_record_id)
                )

                cursor.execute(
                    """
                    UPDATE public."Records"
                    SET name = %s
                    WHERE record_id = %s;
                    """,
                    (second_name, first_record_id)
                )

                cursor.execute(
                    """
                    UPDATE public."Records"
                    SET identity_updated_at = NOW()
                    WHERE record_id IN (%s, %s);
                    """,
                    (first_record_id, second_record_id)
                )

        return {"message": "Playlists swapped successfully."}

    except UniqueViolation:
        raise HTTPException(
            status_code=409,
            detail="Swap conflicts with an existing record or playlist entry."
        )

    except ForeignKeyViolation:
        raise HTTPException(
            status_code=400,
            detail="Swap violates a database relationship."
        )

# Route to establish a correct setup
@app.get("/")
def root():
    return {"message": "Welcome to Blank Grooves!"}

# Get all records belonging to a specific user
@app.get("/records")
def get_records():
    print("GET /records: Started", flush=True)
    with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
        with conn.cursor() as cursor:
            cursor.execute(
                """
                SELECT R.record_id, R.name, R.nfc_uid, V.color, R.registered_at
                FROM public."Records" R
                JOIN public."ValidNFC" V ON R.nfc_uid = V.nfc_uid
                WHERE R.owner_uid = %s
                ORDER BY R.registered_at DESC;
                """,
                (MY_USER_ID,)
            )
            print("GET /records: Finished", flush=True)
            return cursor.fetchall()

# Creates and uploads a new record, registering it to the user
@app.post("/records", status_code=201)
def create_record(nfc_uid: str = Body(), name: str = Body()):
    try:
        with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
            with conn.cursor() as cursor:
                cursor.execute(
                    """
                    INSERT INTO public."Records" (owner_uid, nfc_uid, name)
                    VALUES (%s, %s, %s)
                    RETURNING record_id;
                    """,
                    (MY_USER_ID, nfc_uid.upper(), name)
                )
                return cursor.fetchone()

    except UniqueViolation:
        raise HTTPException(
            status_code=409,
            detail="This record's ID or name is already in use."
        )

    except ForeignKeyViolation:
        raise HTTPException(
            status_code=400,
            detail="Invalid NFC tag or record owner."
        )

    except CheckViolation:
        raise HTTPException(
            status_code=400,
            detail="Record data violates database constraints."
        )

# Updates a record's name
@app.patch("/records/{record_id}")
def update_record(record_id: UUID, name: str = Body(embed=True)):
    
    if not (1 <= len(name) <= 100) or name != name.strip():
        raise HTTPException(
            status_code=400,
            detail="Name must be 1-100 characters without leading or trailing spaces."
        )

    try:
        with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
            with conn.cursor() as cursor:
                cursor.execute(
                    """
                    UPDATE public."Records"
                    SET name = %s,
                        identity_updated_at = CASE
                        WHEN name IS DISTINCT FROM %s THEN NOW()
                        ELSE identity_updated_at
                        END
                    WHERE record_id = %s AND owner_uid = %s;
                    """,
                    (name, name, record_id, MY_USER_ID)
                )

                if cursor.rowcount == 0:
                    raise HTTPException(
                        status_code=404,
                        detail="Record not found."
                    )
                
    except UniqueViolation:
        raise HTTPException(
            status_code=409,
            detail="You already have a record with this name."
        )

# Removes a record from a user's account
@app.delete("/records/{record_id}")
def delete_record(record_id: UUID):
    with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
        with conn.cursor() as cursor:
            cursor.execute(
                """
                DELETE FROM public."Records"
                WHERE record_id = %s AND owner_uid = %s
                """,
                (record_id, MY_USER_ID)
            )

            if cursor.rowcount == 0:
                raise HTTPException(
                    status_code=404,
                    detail="Record not found."
                )

# Get all songs belonging to a specific record
@app.get("/records/{record_id}/songs")
def get_songs_from_record(record_id: UUID):
    with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
        with conn.cursor() as cursor:

            cursor.execute(
                """
                SELECT 1
                FROM public."Records"
                WHERE record_id = %s AND owner_uid = %s;
                """,
                (record_id, MY_USER_ID)
            )

            if cursor.fetchone() is None:
                raise HTTPException(
                    status_code=400,
                    detail="No record found."
                )

            cursor.execute(
                """
                SELECT RS.track_id, RS.playlist_position, S.song_title, S.artist_name, S.duration_ms
                FROM public."RecordSongs" RS JOIN public."Records" R
                    ON RS.record_id = R.record_id
                    JOIN public."Songs" S
                    ON RS.track_id = S.track_id
                WHERE RS.record_id = %s AND R.owner_uid = %s
                ORDER BY playlist_position;
                """,
                (record_id, MY_USER_ID,)
            )
            return cursor.fetchall()

# Creates and uploads a new song in the given position, to the given record's playlist
@app.post("/records/{record_id}/songs", status_code=201)
def add_song(record_id: UUID, track_id: str = Body(), song_title: str = Body(), artist_name: str = Body(), duration_ms: int = Body()):
    try:
        with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
            with conn.cursor() as cursor:

                cursor.execute(
                    """
                    SELECT 1
                    FROM public."Records"
                    WHERE record_id = %s AND owner_uid = %s
                    FOR UPDATE;
                    """,
                    (record_id, MY_USER_ID)
                )
                
                if cursor.fetchone() is None:
                    raise HTTPException(
                        status_code=404,
                        detail="No record found."
                    )

                cursor.execute(
                    """
                    INSERT INTO public."Songs" (track_id, song_title, artist_name, duration_ms)
                    VALUES (%s, %s, %s, %s)
                    ON CONFLICT (track_id) DO NOTHING;
                    """,
                    (track_id, song_title, artist_name, duration_ms)
                )

                cursor.execute(
                    """
                    SELECT COALESCE(MAX(playlist_position), 0) + 1 AS next_position
                    FROM public."RecordSongs"
                    WHERE record_id = %s;
                    """,
                    (record_id,)
                )
                next_position = cursor.fetchone()["next_position"]

                cursor.execute(
                    """
                    INSERT INTO public."RecordSongs" (record_id, track_id, playlist_position)
                    VALUES (%s, %s, %s);
                    """,
                    (record_id, track_id, next_position)
                )

    except UniqueViolation:
        raise HTTPException(
            status_code=409,
            detail="This track or playlist position is already in use."
        )

    except ForeignKeyViolation:
        raise HTTPException(
            status_code=400,
            detail="Invalid record Id."
        )

    except CheckViolation:
        raise HTTPException(
            status_code=400,
            detail="Song data violates database constraints."
        )

# Removes a song from a record's playlist
@app.delete("/records/{record_id}/songs/{track_id}", status_code=204)
def delete_song(record_id: UUID, track_id: str):
    with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
        with conn.cursor() as cursor:

            cursor.execute(
                """
                SELECT 1
                FROM public."Records"
                WHERE record_id = %s AND owner_uid = %s
                FOR UPDATE;
                """,
                (record_id, MY_USER_ID)
            )
                            
            if cursor.fetchone() is None:
                raise HTTPException(
                    status_code=404,
                    detail="No record found."
                )
                

            cursor.execute(
                """
                DELETE FROM public."RecordSongs"
                WHERE record_id = %s AND track_id = %s
                RETURNING playlist_position;
                """,
                (record_id, track_id)
            )

            deleted_song = cursor.fetchone()

            if deleted_song is None:
                raise HTTPException(
                    status_code=404,
                    detail="Song not found."
                )

            playlist_position = deleted_song["playlist_position"]

            cursor.execute(
                """
                SELECT playlist_position
                FROM public."RecordSongs"
                WHERE record_id = %s AND playlist_position > %s
                ORDER BY playlist_position ASC;
                """,
                (record_id, playlist_position)
            )

            positions = [
                row["playlist_position"]
                for row in cursor.fetchall()
            ]

            for position in positions:
                cursor.execute(
                    """
                    UPDATE public."RecordSongs"
                    SET playlist_position = %s
                    WHERE record_id = %s AND playlist_position = %s;
                    """,
                    (position - 1, record_id, position)
                )

@app.patch("/records/{record_id}/songs/{track_id}/move/{direction}")
def move_song(record_id: UUID, track_id: str, direction: str):

    if direction not in ("up", "down"):
        raise HTTPException(
            status_code=400,
            detail="Direction must be 'up' or 'down'."
        )

    with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
        with conn.cursor() as cursor:

            cursor.execute(
                """
                SELECT 1
                FROM public."Records"
                WHERE record_id = %s AND owner_uid = %s
                FOR UPDATE;
                """,
                (record_id, MY_USER_ID)
            )

            if cursor.fetchone() is None:
                raise HTTPException(
                    status_code=404,
                    detail="Record not found."
                )

            cursor.execute(
                """
                SELECT playlist_position
                FROM public."RecordSongs"
                WHERE record_id = %s AND track_id = %s;
                """,
                (record_id, track_id)
            )

            song = cursor.fetchone()

            if song is None:
                raise HTTPException(
                    status_code=404,
                    detail="Song not found."
                )

            playlist_position = song["playlist_position"]

            if direction == "up":
                cursor.execute(
                    """
                    SELECT MAX(playlist_position) AS target
                    FROM public."RecordSongs"
                    WHERE record_id = %s AND playlist_position < %s;
                    """,
                    (record_id, playlist_position)
                )
            else:
                cursor.execute(
                    """
                    SELECT MIN(playlist_position) AS target
                    FROM public."RecordSongs"
                    WHERE record_id = %s AND playlist_position > %s;
                    """,
                    (record_id, playlist_position)
                )

            target = cursor.fetchone()["target"]

            if target is None:
                raise HTTPException(
                    status_code=400,
                    detail="Song cannot move further in that direction."
                )

            cursor.execute(
                """
                SELECT COALESCE(MAX(playlist_position), 0) + 1 AS temp
                FROM public."RecordSongs"
                WHERE record_id = %s;
                """,
                (record_id,)
            )
            temp = cursor.fetchone()["temp"]

            cursor.execute(
                """
                UPDATE public."RecordSongs"
                SET playlist_position = %s
                WHERE record_id = %s AND playlist_position = %s;
                """,
                (temp, record_id, playlist_position)
            )

            cursor.execute(
                """
                UPDATE public."RecordSongs"
                SET playlist_position = %s
                WHERE record_id = %s AND playlist_position = %s;
                """,
                (playlist_position, record_id, target)
            )

            cursor.execute(
                """
                UPDATE public."RecordSongs"
                SET playlist_position = %s
                WHERE record_id = %s AND playlist_position = %s;
                """,
                (target, record_id, temp)
            )
            return {"message": "Song moved successfully."}

# Retrieves available record colors for collection report filters
@app.get("/report/colors")
def get_report_colors():
    with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
        with conn.cursor() as cursor:
            cursor.execute(
                """
                SELECT color
                FROM public."RecordColors"
                ORDER BY color;
                """
            )
            return [row["color"] for row in cursor.fetchall()]

# Generates a filtered report of the user's record collection
@app.get("/report")
def get_report(
    color: str | None = None,
    min_songs: int | None = None,
    max_songs: int | None = None,
    min_duration: int | None = None,
    max_duration: int | None = None,
    identity_after: datetime | None = None,
    identity_before: datetime | None = None,
    required_song: str | None = None,
    required_artist: str | None = None,
    sort: str = "name_asc"
):
    with psycopg.connect(DATABASE_URL, row_factory=dict_row) as conn:
        with conn.cursor() as cursor:

            if min_songs is not None and min_songs < 0:
                raise HTTPException(400, "Minimum songs cannot be negative.")
            if max_songs is not None and max_songs < 0:
                raise HTTPException(400, "Maximum songs cannot be negative.")
            if min_songs is not None and max_songs is not None:
                if min_songs > max_songs:
                    raise HTTPException(400, "Minimum songs exceeds maximum songs.")

            if min_duration is not None and min_duration < 0:
                raise HTTPException(400, "Minimum duration cannot be negative.")
            if max_duration is not None and max_duration < 0:
                raise HTTPException(400, "Maximum duration cannot be negative.")
            if min_duration is not None and max_duration is not None:
                if min_duration > max_duration:
                    raise HTTPException(400, "Minimum duration exceeds maximum duration.")

            now = datetime.now(timezone.utc)
            if identity_after is not None:
                if identity_after.utcoffset() is None:
                    raise HTTPException(400, "Identity start date must include a timezone.")
                if identity_after > now:
                    raise HTTPException(400, "Identity start date cannot be in the future.")

            if identity_before is not None:
                if identity_before.utcoffset() is None:
                    raise HTTPException(400, "Identity end date must include a timezone.")
                if identity_before > now:
                    raise HTTPException(400, "Identity end date cannot be in the future.")

            if identity_after is not None and identity_before is not None:
                if identity_after > identity_before:
                    raise HTTPException(400, "Identity start date cannot be later than the end date.")

            match sort:
                case "name_asc":
                    asc_dsc = "ASC"
                    attr = "R.name"
                case "name_desc":
                    asc_dsc = "DESC"
                    attr = "R.name"
                case "most_songs":
                    asc_dsc = "DESC"
                    attr = "COUNT(RS.track_id)"
                case "longest_duration":
                    asc_dsc = "DESC"
                    attr = "COALESCE(SUM(S.duration_ms), 0)"
                case "newest_identity":
                    asc_dsc = "DESC"
                    attr = "R.identity_updated_at"
                case _:
                    raise HTTPException(
                        status_code=400,
                        detail="Invalid sorting option."
                    )

            cursor.execute(
                f"""
                SELECT R.record_id, R.name, V.color, R.identity_updated_at, COUNT(RS.track_id) AS song_count, COALESCE(SUM(S.duration_ms), 0) AS duration_ms
                FROM public."Records" R JOIN public."ValidNFC" V
                    ON R.nfc_uid = V.nfc_uid
                    LEFT JOIN public."RecordSongs" RS
                    ON R.record_id = RS.record_id
                    LEFT JOIN public."Songs" S
                    ON RS.track_id = S.track_id
                WHERE (R.owner_uid = %s)
                    AND (%s::text IS NULL OR V.color = %s)
                    AND (%s::timestamptz IS NULL OR R.identity_updated_at >= %s)
                    AND (%s::timestamptz IS NULL OR R.identity_updated_at <= %s)
                GROUP BY R.record_id, R.name, V.color, R.identity_updated_at
                HAVING (%s::integer IS NULL OR COUNT(RS.track_id) >= %s)
                    AND (%s::integer IS NULL OR COUNT(RS.track_id) <= %s)
                    AND (%s::bigint IS NULL OR COALESCE(SUM(S.duration_ms), 0) >= %s)
                    AND (%s::bigint IS NULL OR COALESCE(SUM(S.duration_ms), 0) <= %s)
                    AND ((%s::text IS NULL AND %s::text IS NULL)
                        OR R.record_id IN (SELECT RS2.record_id
                                        FROM public."RecordSongs" RS2 JOIN public."Songs" S2
                                            ON RS2.track_id = S2.track_id
                                        WHERE RS2.record_id = R.record_id
                                            AND (%s::text IS NULL OR S2.song_title = %s)
                                            AND (%s::text IS NULL OR S2.artist_name = %s)))
                    ORDER BY {attr} {asc_dsc};
                """,
                (MY_USER_ID, color, color, identity_after, identity_after, 
                 identity_before, identity_before, min_songs, min_songs, 
                 max_songs, max_songs, min_duration, min_duration, 
                 max_duration, max_duration, required_song, required_artist, 
                 required_song, required_song, required_artist, required_artist)
            )

            results = cursor.fetchall()
            return {
                "total_records": len(results),
                "total_songs": sum(row["song_count"] for row in results),
                "records": results
            }