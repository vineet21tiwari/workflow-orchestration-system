import React from 'react';
import { View, Text, StyleSheet } from 'react-native';

export default function WalletCard({ name, amount, impression }) {
  return (
    <View style={styles.card}>
      <Text style={styles.title}>{name}</Text>
      <Text style={styles.amount}>{amount}</Text>
      <Text style={styles.impression}>{impression}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  card: {
    backgroundColor: '#fff',
    padding: 15,
    margin: 10,
    borderRadius: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 5,
  },
  title: {
    fontSize: 16,
    fontWeight: 'bold',
  },
  amount: {
    fontSize: 14,
    marginVertical: 5,
  },
  impression: {
    fontSize: 12,
    color: 'green',
  },
});
