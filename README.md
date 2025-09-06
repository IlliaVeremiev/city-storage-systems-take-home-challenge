# README

Author: `Illia Veremiev`

## How to run

The `Dockerfile` defines a self-contained Java/Gradle reference environment.
Build and run the program using [Docker](https://docs.docker.com/get-started/get-docker/):

```
$ docker build -t challenge .
$ docker run --rm -it challenge --auth=<token>
```

Feel free to modify the `Dockerfile` as you see fit.

If java `21` or later is installed locally, run the program directly for convenience:

```
$ ./gradlew run --args="--auth=<token>"
```

## Discard criteria

###### Condition:

When storage is full, `Order` with the shortest time to live will be discarded from shelf.

Ideally I would like consult kitchen staff and product manager to understand real world priorities.
For current implementation I decided discarding orders that are about to expire soon.

###### Implementation:

When an order goes into storage, `OrderRecord` created with calculated `expiresAt` value based on its current freshness
and temperature match. Storage saves orders as OrderRecords in records map to provide fast selection by id.
Apart from that it stores OrderRecords into recordLifetimeIndex PriorityQueue which sorts orders based on `expiresAt`
value. Select next order for discard is instant as just `peek` head element from queue.
Adding new orders is O(log n), discarding is O(1).

## Concurrency

Order placement and pickup operations are submitted as tasks to the event loop and executed sequentially.
Inspired by Netty's design rather than traditional locking. This eliminates race conditions and reduces expensive thread
context switches.
