# DSE Phase 3 — Flink Sensor Monitoring

## 0. Prereqs (one-time, Windows 11)

You need JDK 11 and Maven on PATH. Quick check:

```powershell
java -version    # must be 11.x
mvn -version
```

If missing: install Temurin JDK 11 and Apache Maven, then re-open the terminal.

## 1. Build the fat JAR

From the project root (the folder containing `pom.xml`):

```powershell
mvn clean package
```

Output: `target\flink-sensor-monitoring-1.0-SNAPSHOT.jar`

## 2. (Re)start the cluster with the updated compose file

Replace the old `docker-compose.yml` with the one in `docker\`. Then from that folder:

```powershell
docker-compose down
docker-compose up -d
docker-compose ps         # should show jobmanager + taskmanager Up
```

Web UI: http://localhost:8081 — confirm 2 task slots, 1 task manager.

## 3. Submit the job

Option A — via the Web UI:
- Go to http://localhost:8081 → "Submit New Job" → upload the JAR → Submit.
- **TAKE SCREENSHOT** of the running job's DAG (this is your evidence for Section 4).

Option B — via CLI (replace container name with whatever `docker-compose ps` shows):

```powershell
docker cp target\flink-sensor-monitoring-1.0-SNAPSHOT.jar flink-app-jobmanager-1:/opt/flink/job.jar
docker exec flink-app-jobmanager-1 flink run -d /opt/flink/job.jar
```

## 4. What to screenshot for the report

| # | Screenshot | Where to find it |
|---|------------|------------------|
| 1 | Web UI Overview showing 2 task slots, 1 TM, job RUNNING | http://localhost:8081 |
| 2 | Job DAG (operator graph) | Click the running job in Web UI |
| 3 | Checkpoint history (some completed) | Running job → Checkpoints tab |
| 4 | TaskManager metrics (CPU / heap) | Task Managers → click your TM |
| 5 | Stdout showing AVG and ALERT lines | `docker logs --tail 200 flink-app-taskmanager-1` |
| 6 | `docker stats` once during load | run in PowerShell during a 30s window |

## 5. Tests to run (and document in Section 4)

### 5.1 Functional / correctness
```powershell
docker logs --tail 100 flink-app-taskmanager-1 | Select-String "AVG|ALERT"
```
You should see one AVG line per sensor every ~10s, with occasional ALERT lines when avg > 75 C.

### 5.2 Web UI verification
Open the job, confirm: 4 operators in the DAG, parallelism 2, "RUNNING" status, no exceptions tab content.

### 5.3 Fault-tolerance / checkpoint recovery
```powershell
docker kill flink-app-taskmanager-1
# wait ~30s, then:
docker start flink-app-taskmanager-1
```
The Web UI should show the job re-attempting, then resuming from the last checkpoint. Screenshot the exception/recovery in the job's "Exceptions" tab and the new running state. **This is gold for Section 4 — it directly demonstrates exactly-once recovery, which you cited in Phase 2.**

### 5.4 Throughput sanity check
In the job's operator metrics, note "Records sent" for the source after 60s. Roughly 40 events/sec × 60s ≈ 2400.

## 6. Stop everything

```powershell
docker-compose down
```
