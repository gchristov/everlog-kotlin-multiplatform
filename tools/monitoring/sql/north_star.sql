-- The North Star: weekly active lifters, people with 2+ real workouts in a week (Monday to Sunday),
-- since the week of 5 Oct 2026, when set events began, split into the loyal core and new users since onboarding v1 (2026-10-08).
-- A real workout is finished, lasted 10+ minutes and had 3+ sets completed. Analytics don't send a
-- workout's length or sets, so both are worked out on the device: from its last workout_started
-- to the workout_completed, counting the set_completed and set_group_completed events in between.
-- App versions that never send set events (before 2.15.0) only need the 10 minutes.
-- Real users only, with the same filters as core.sql.
WITH excluded AS (
  SELECT DISTINCT user_pseudo_id AS device FROM `everlog-prod.analytics_173607556.events_*`
  WHERE platform = 'ANDROID' AND (
    user_id IN ('V23IEC4EeqadnnbeqUGWZEgFXmC2', 'YOjJX6BgCDVQFZGM9kPFHAW8JfV2')
    OR app_info.version LIKE '%nightly%' OR app_info.version LIKE '%-local%'
    OR app_info.install_source = 'manual_install')
),
ev AS (
  SELECT user_pseudo_id AS device, COALESCE(user_id, user_pseudo_id) AS lifter, event_name,
    TIMESTAMP_MICROS(event_timestamp) AS ts, geo.country AS country, app_info.version AS version,
    IF(event_name IN ('set_completed', 'set_group_completed'), 1, 0) AS is_set
  FROM `everlog-prod.analytics_173607556.events_*`
  WHERE platform = 'ANDROID' AND _TABLE_SUFFIX >= '20261005' AND _TABLE_SUFFIX NOT LIKE 'intraday%'
    AND event_name IN ('workout_started', 'set_completed', 'set_group_completed',
                       'workout_completed', 'workout_service_workout_completed')
    AND user_pseudo_id NOT IN (SELECT device FROM excluded)
),
versions_with_sets AS (
  SELECT DISTINCT version FROM ev WHERE is_set = 1
),
counted AS (
  SELECT *, SUM(is_set) OVER (PARTITION BY device ORDER BY ts ROWS UNBOUNDED PRECEDING) AS sets_so_far
  FROM ev
),
since_start AS (
  SELECT *,
    LAST_VALUE(IF(event_name = 'workout_started', ts, NULL) IGNORE NULLS)
      OVER (PARTITION BY device ORDER BY ts ROWS UNBOUNDED PRECEDING) AS started,
    LAST_VALUE(IF(event_name = 'workout_started', sets_so_far, NULL) IGNORE NULLS)
      OVER (PARTITION BY device ORDER BY ts ROWS UNBOUNDED PRECEDING) AS sets_at_start
  FROM counted
),
real_workouts AS (
  SELECT lifter, DATE(ts) AS day
  FROM since_start
  WHERE event_name IN ('workout_completed', 'workout_service_workout_completed')
    AND IFNULL(country, '') != ''
    AND TIMESTAMP_DIFF(ts, started, SECOND) >= 600
    AND (sets_so_far - sets_at_start >= 3 OR version NOT IN (SELECT version FROM versions_with_sets))
),
-- New users since onboarding v1: an account registered since then, or a device with no account
-- installed since then
new_lifters AS (
  SELECT DISTINCT COALESCE(user_id,
    (SELECT value.string_value FROM UNNEST(event_params) WHERE key = 'userId')) AS lifter
  FROM `everlog-prod.analytics_173607556.events_*`
  WHERE platform = 'ANDROID' AND _TABLE_SUFFIX >= '20261008' AND event_name = 'user_registered'
  UNION DISTINCT
  SELECT user_pseudo_id FROM `everlog-prod.analytics_173607556.events_*`
  WHERE platform = 'ANDROID' AND event_name = 'first_open' AND user_id IS NULL
  GROUP BY user_pseudo_id
  HAVING MIN(event_date) >= '20261008'
),
weekly AS (
  SELECT DATE_TRUNC(day, WEEK(MONDAY)) AS week, lifter
  FROM real_workouts
  GROUP BY week, lifter
  HAVING COUNT(*) >= 2
)
SELECT FORMAT_DATE('%F', week) AS week,
  COUNTIF(lifter NOT IN (SELECT lifter FROM new_lifters WHERE lifter IS NOT NULL)) AS core,
  COUNTIF(lifter IN (SELECT lifter FROM new_lifters WHERE lifter IS NOT NULL)) AS new_since_v1
FROM weekly
GROUP BY week
ORDER BY week
